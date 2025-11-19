package com.example.starter;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.VerticleBase;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

public class MainVerticle extends VerticleBase {

  @Override
  public Future<?> start() throws Exception {
    // Router
    Router router = Router.router(vertx);
    router.get("/").handler(ctx -> {
      propagateHeaders(ctx);
      ctx.response()
        .putHeader("content-type", "text/plain")
        .end("Hello from Vert.x 5!");
    });


    // Create HTTP server
    Promise<Void> promise = Promise.promise();
    vertx.createHttpServer()
      .requestHandler(router)
      .listen(8888)
      .onSuccess(server -> System.out.println("Server running on port " + server.actualPort()))
      .onFailure(err -> System.err.println("Failed to start server: " + err.getMessage()));

    return promise.future();
  }

    private void propagateHeaders(RoutingContext ctx) {
      ctx.request().headers().forEach(header -> {
        String key = header.getKey();
        if ("traceparent".equalsIgnoreCase(key) || "abc".equalsIgnoreCase(key)) {
          System.out.println("forwarding " + key + " header to downstream!");
          ctx.response().putHeader(key, header.getValue());
        }
      });
    }

  @Override
  public Future<?> stop() throws Exception {
    // If you had cleanup, do it here. For this simple proxy, nothing special is needed.
    return Future.succeededFuture();
  }
}
