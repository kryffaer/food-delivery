import json
import time
import unittest
import uuid
from decimal import Decimal
from urllib.error import HTTPError
from urllib.request import Request, urlopen


def request(port, path, method="GET", body=None, token=None, expected=200):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = json.dumps(body).encode() if body is not None else None
    req = Request(f"http://127.0.0.1:{port}{path}", data=data, headers=headers, method=method)
    try:
        response = urlopen(req, timeout=20)
    except HTTPError as error:
        response = error
    with response:
        content = response.read()
        allowed = expected if isinstance(expected, tuple) else (expected,)
        if response.status not in allowed:
            raise AssertionError(f"{method} {path}: expected {expected}, got {response.status}: {content!r}")
        return json.loads(content) if content else None


def customer_token():
    credentials = {"email": f"system-{uuid.uuid4().hex}@example.test", "password": "integration-test-secret"}
    request(8081, "/api/v1/auth/register", "POST",
            {**credentials, "phone": "123", "fullName": "System Test"})
    return request(8081, "/api/v1/auth/login", "POST", credentials)["token"]


class FoodDeliverySystemTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.token = customer_token()
        cls.other_token = customer_token()
        cls.restaurant = request(8082, "/api/v1/restaurants", "POST",
                                 {"name": "Test cafe", "address": "Main Street 10"},
                                 cls.token, expected=201)["id"]

        # HTTP health can be UP before the first gRPC call completes.
        quote_deadline = time.monotonic() + 60
        while time.monotonic() < quote_deadline:
            result = request(8083, "/api/v1/orders", "POST",
                             {"restaurantId": cls.restaurant,
                              "lines": [{"itemId": str(uuid.uuid4()), "quantity": 1}]},
                             cls.token, expected=(400, 503))
            if result["status"] == 400:
                break
            time.sleep(1)
        else:
            raise AssertionError("The order service could not reach the catalog over gRPC")

    def add_item(self, name, price, category=None):
        return request(8082, f"/api/v1/restaurants/{self.restaurant}/menu", "POST",
                       {"name": name, "price": price, "categoryId": category},
                       self.token, expected=201)["id"]

    def wait_for_order(self, order_id, expected_status):
        deadline = time.monotonic() + 60
        while time.monotonic() < deadline:
            value = request(8083, f"/api/v1/orders/{order_id}", token=self.token)
            if value["status"] == expected_status:
                return value
            self.assertEqual("PENDING_PAYMENT", value["status"])
            time.sleep(0.5)
        self.fail(f"Order {order_id} did not reach {expected_status}")

    def test_credentials_and_resource_ownership(self):
        request(8081, "/api/v1/addresses", expected=401)
        request(8083, "/api/v1/orders/cart", token="invalid.jwt.token", expected=401)
        request(8081, "/api/v1/addresses", "POST", {"label": "Home", "address": "Main 1"},
                self.token, expected=201)
        self.assertEqual([], request(8081, "/api/v1/addresses", token=self.other_token))
        request(8082, f"/api/v1/restaurants/{self.restaurant}/menu", "POST",
                {"name": "Tea", "price": 25}, self.other_token, expected=404)

    def test_menu_cache_is_invalidated_when_catalog_changes(self):
        route = f"/api/v1/restaurants/{self.restaurant}"
        category = request(8082, f"{route}/categories", "POST", {"name": "Desserts"},
                           self.token, expected=201)["id"]
        before = request(8082, f"{route}/menu")
        self.assertEqual(before, request(8082, f"{route}/menu"))
        item_id = self.add_item("Cake", 199, category)
        after = request(8082, f"{route}/menu")
        self.assertEqual(len(before) + 1, len(after))
        self.assertIn((item_id, category), [(item["id"], item["categoryId"]) for item in after])

    def test_checkout_uses_grpc_catalog_prices_and_kafka_approval(self):
        item = self.add_item("Soup", 450.25)
        lines = [{"itemId": item, "quantity": 2}]
        request(8083, "/api/v1/orders/cart", "PUT", {"restaurantId": self.restaurant, "lines": lines}, self.token)
        self.assertEqual(lines, request(8083, "/api/v1/orders/cart", token=self.token)["lines"])
        created = request(8083, "/api/v1/orders/cart/checkout", "POST", token=self.token, expected=201)
        self.assertEqual("PENDING_PAYMENT", created["status"])
        paid = self.wait_for_order(created["id"], "PAID")
        self.assertEqual(Decimal("900.50"), Decimal(str(paid["totalAmount"])))
        request(8083, f"/api/v1/orders/{paid['id']}", token=self.other_token, expected=404)

        payment = f"/api/v1/payments/{paid['id']}"
        self.assertTrue(request(8084, payment, token=self.token)["approved"])
        refund = request(8084, f"{payment}/refund", "PUT", token=self.token)
        self.assertEqual(refund, request(8084, f"{payment}/refund", "PUT", token=self.token))
        request(8084, f"{payment}/refund", "PUT", token=self.other_token, expected=404)

    def test_declined_payment_cancels_order(self):
        item = self.add_item("Large platter", 5400)
        created = request(8083, "/api/v1/orders", "POST",
                          {"restaurantId": self.restaurant,
                           "lines": [{"itemId": item, "quantity": 1}]}, self.token, expected=201)
        cancelled = self.wait_for_order(created["id"], "CANCELLED")
        payment = f"/api/v1/payments/{cancelled['id']}"
        self.assertFalse(request(8084, payment, token=self.token)["approved"])
        request(8084, f"{payment}/refund", "PUT", token=self.token, expected=404)

    def test_invalid_catalog_item_is_rejected_before_checkout(self):
        request(8083, "/api/v1/orders", "POST",
                {"restaurantId": self.restaurant,
                 "lines": [{"itemId": str(uuid.uuid4()), "quantity": 1}]},
                self.token, expected=400)


if __name__ == "__main__":
    unittest.main(verbosity=2)
