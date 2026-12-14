package de.hawhamburg.se.issuetracker;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.http.staticfiles.Location;

import java.nio.file.Path;
import java.util.Map;
import java.util.NoSuchElementException;

public final class Application {
    private Application() {
    }

    public static void main(String[] args) {
        var repository = new IssueRepository(Path.of("data", "issues.json"));
        var controller = new IssueController(repository);

        var app = Javalin.create(config -> {
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });

            config.routes.get("/api/issues", controller::getAll);
            config.routes.get("/api/issues/stats", controller::getStatistics);
            config.routes.post("/api/issues", controller::create);
            config.routes.put("/api/issues/{id}", controller::update);
            config.routes.delete("/api/issues/{id}", controller::delete);
            config.routes.patch("/api/issues/{id}/status", controller::updateStatus);

            config.routes.exception(IllegalArgumentException.class, (exception, context) ->
                    context.status(HttpStatus.BAD_REQUEST)
                            .json(Map.of("fehler", exception.getMessage()))
            );
            config.routes.exception(NoSuchElementException.class, (exception, context) ->
                    context.status(HttpStatus.NOT_FOUND)
                            .json(Map.of("fehler", exception.getMessage()))
            );
        });

        app.start(7070);
    }
}
