package net.kapitencraft.kap_lib.publish;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.kapitencraft.kap_lib.publish.depends.DependencyInfo;
import net.kapitencraft.kap_lib.publish.info.ArtifactInfo;
import net.kapitencraft.kap_lib.publish.info.Config;
import net.kapitencraft.kap_lib.publish.info.ModInfo;

import javax.net.ssl.HttpsURLConnection;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.util.*;

public class CurseforgePublish {

    private static final String API_URL = "https://minecraft.curseforge.com/api/projects/";

    /**
     * @param config the config to use for the publishing
     * @param client the Http client used to publish the resource
     * @param sources the sources to publish. will only accept the primary source as curseforge API doesn't allow for other archives to be added
     * @param info   the result info to store the version id for further use
     */
    static void publish(Config config, HttpClient client, List<AutoPublisher.Source> sources, AutoPublisher.ResultInfo info) {
        ModInfo modInfo = config.modInfo();
        try {
            File mainFile = AutoPublisher.findPrimary(sources);

            String boundary = "----Boundary" + UUID.randomUUID();
            List<String> versions = new ArrayList<>();
            versions.add("Neoforge");
            versions.add(config.mcVersion());
            versions.addAll(config.environment().getSides());

            // Add text part
            String requestData = getMetaData(boundary, modInfo.name(), modInfo.version(), config.archives(), config.dependencies(), versions.toArray(String[]::new), config.changelogInfo().format());

            // Add file part
            String fileHeader = getFileHeader(boundary, mainFile);

            byte[] fileData = Files.readAllBytes(mainFile.toPath());

            String fileFooter = "\r\n--" + boundary + "--\r\n";

            byte[] requestBody = AutoPublisher.concat(
                    requestData.getBytes(),
                    fileHeader.getBytes(),
                    fileData,
                    fileFooter.getBytes()
            );

            //can not send other files to API

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + config.curseforgeId() + "/upload-file"));
            appendAuth(builder, config, modInfo.name(), modInfo.version());
            builder.header("Accept", "application/json");
            builder.header("Content-Type", "multipart/form-data; boundary=" + boundary);
            HttpRequest request = builder.POST(HttpRequest.BodyPublishers.ofByteArray(requestBody)).build();

            AutoPublisher.LOGGER.info("publishing curseforge...");
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            //response
            int responseCode = response.statusCode();

            if (responseCode != HttpsURLConnection.HTTP_OK) {
                AutoPublisher.LOGGER.error("failed: {}", responseCode);
                AutoPublisher.LOGGER.warn(response.body());
                return;
            }

            try {
                Map<String, Object> data = AutoPublisher.GSON.fromJson(response.body(), Map.class);
                String id = data.get("id").toString();
                AutoPublisher.LOGGER.info("successfully created new version with id '{}'", id);
                info.curseforgeVersionId = id;
            } catch (JsonSyntaxException e) {
                AutoPublisher.LOGGER.error("error parsing response: {}", e.getMessage());
                AutoPublisher.LOGGER.error("response: {}", response.body());
            }

        } catch (Exception e) {
            AutoPublisher.LOGGER.error("Error accessing API: {}", e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    private static void appendAuth(HttpRequest.Builder request, Config config, String modName, String modVersion) {
        request.header("User-Agent", String.format(config.authorInfo().name() + "/%s/%s (%s)", modName, modVersion, config.authorInfo().email()));
        request.header("X-Api-Token", AutoPublisher.getAuth(false));
    }

    private static String getMetaData(String boundary, String modName, String modVersion, ArtifactInfo[] extraFiles, DependencyInfo[] dependencies, String[] versionData, String changelogStyle) throws IOException {
        return """
                --%s\r
                Content-Disposition: form-data; name="metadata"\r
                Content-Type: application/json\r
                \r
                %s\r
                """.formatted(boundary, getVersionData(modName, modVersion, changelogStyle, dependencies, extraFiles, versionData));
    }

    private static String getVersionData(String modName, String changelogStyle, String modVersion, DependencyInfo[] dependencies, ArtifactInfo[] extraFiles, String[] versionData) throws IOException {
        Map<String, Object> data = new HashMap<>();

        data.put("changelog", AutoPublisher.getChangelog());
        data.put("changelogType", changelogStyle);
        data.put("displayName", String.format("%s v%s", modName, modVersion));
        data.put("gameVersionNames", versionData);
        data.put("releaseType", "release");
        addDependencies(dependencies, data);

        return AutoPublisher.GSON.toJson(data);
    }

    // Helper method to add a file field
    private static String getFileHeader(String boundary, File file) {
        return """
                --%s\r
                Content-Disposition: form-data; name="file"; filename="%s"\r
                Content-Type:application/java-archive\r
                \r
                """.formatted(boundary, file.getName());
    }

    private static void addDependencies(DependencyInfo[] dependencies, Map<String, Object> data) throws IOException {
        if (dependencies == null || dependencies.length < 1)
            return; //no need to add all this information if there's no dependency to add
        Map<String, Object> map = new HashMap<>();
        List<JsonObject> dependencyData = new ArrayList<>();
        map.put("projects", dependencyData);

        for (DependencyInfo info : dependencies) {
            dependencyData.add(info.toCurseforgeDependency());
        }

        data.put("relations", map);
    }
}
