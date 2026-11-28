# Server deployment

GitHub Actions builds the same image that it uses for integration tests. Successful pushes to main publish a food-delivery-server-image artifact on the workflow run. Download and unpack the artifact before deploying.

The deployment uses the dedicated directory /home/kiseleva and Compose project kiseleva-food-delivery. Copy docker-compose.yml, compose.server.yml, deploy/gateway.conf, deploy/server.sh and docker/kafka-health.sh to that directory, preserving the subdirectories. Load the archive into Docker on the server and start the stack:

~~~
docker image load -i food-delivery-image.tar.gz
sh /home/kiseleva/deploy/server.sh
~~~

The server script creates a local .env with a generated database password on first use. Keep that file with the deployment and out of the repository. The stack joins the existing nginx-proxy network through its gateway only. The database, Redis, Kafka and the application containers have no host port bindings.

The Nginx Proxy Manager host routes kiselevaa.9593647-gu32875.twc1.net to kiseleva-food-delivery:80. The custom HTTP configuration is in deploy/npm-http.conf. Once the certificate is available, add the TLS host and redirect HTTP to HTTPS. Use only disposable demo credentials over HTTP.
