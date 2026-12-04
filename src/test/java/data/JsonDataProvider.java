package data;

import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.testng.annotations.DataProvider;

public class JsonDataProvider {

    private static final String TEST_DATA_DIR = System.getProperty("user.dir") + "/src/test/resources/testdata/";

    @DataProvider(name = "jenkinsJobData")
    public static Object[][] getJenkinsJobData() {
        return loadJsonArray("jenkinsJobs.json");
    }

    @DataProvider(name = "seedJobData")
    public static Object[][] getSeedJobData() {
        return loadJsonArray("seedJobs.json");
    }

    @DataProvider(name = "ciJobData")
    public static Object[][] getCiJobData() {
        return loadJsonArray("ciJobs.json");
    }

    @DataProvider(name = "negativeValidationData")
    public static Object[][] getNegativeValidationData() {
        return loadJsonArray("negative_validation_data.json");
    }

    public static Object[][] loadJsonArray(String fileName) {
        List<Object[]> activeRows = new ArrayList<>();
        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(TEST_DATA_DIR + fileName, StandardCharsets.UTF_8)) {
            JSONArray jsonArray = (JSONArray) parser.parse(reader);

            for (Object item : jsonArray) {
                JSONObject row = (JSONObject) item;
                Object runModeObj = row.get("runMode");
                String runMode = (runModeObj != null) ? runModeObj.toString() : "Y";

                if ("Y".equalsIgnoreCase(runMode)) {
                    activeRows.add(new Object[]{ row });
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load JSON test data from: " + fileName, e);
        }

        return activeRows.toArray(new Object[0][0]);
    }
}
