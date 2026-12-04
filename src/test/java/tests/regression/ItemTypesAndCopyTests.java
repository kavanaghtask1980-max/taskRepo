package tests.regression;

import org.testng.annotations.Test;

import base.BaseTest;

public class ItemTypesAndCopyTests extends BaseTest {

    @Test(priority = 1, groups = {"regression"},
          description = "[JEN-ITM-001] Create and verify a Declarative Pipeline project via New Item")
    public void verifyPipelineProjectCreation() {
        String pipelineName = app.uniqueJobName("e2e-pipeline");

        try {
            app.log("[ItemTypes] Creating Pipeline project: " + pipelineName);
            app.newItem().startPipelineJob(pipelineName);
            app.jobConfig().enterDescription("Automated Pipeline item creation test");
            app.jobConfig().clickSave();

            app.verify().titleContains(pipelineName);
            app.verify().jobExistsViaApi(pipelineName);
        } finally {
            app.api().deleteJob(pipelineName);
        }
    }

    @Test(priority = 2, groups = {"regression"},
          description = "[JEN-ITM-002] Create and verify an organizational Folder via New Item")
    public void verifyFolderCreation() {
        String folderName = app.uniqueJobName("e2e-folder");

        try {
            app.log("[ItemTypes] Creating Folder item: " + folderName);
            app.newItem().startFolderCreation(folderName);
            app.jobConfig().clickSave();

            app.verify().titleContains(folderName);
            app.dashboard().open();
            app.verify().jobListedOnDashboard(folderName);
        } finally {
            app.api().deleteJob(folderName);
        }
    }

    @Test(priority = 3, groups = {"regression"},
          description = "[JEN-ITM-003] Clone an existing Freestyle job using Copy From")
    public void verifyCopyFromExistingItem() {
        String sourceJob = app.uniqueJobName("e2e-source");
        String clonedJob = app.uniqueJobName("e2e-clone");

        try {
            app.jobConfig().createFreestyleJob(sourceJob, "Original source job to clone");

            app.log("[ItemTypes] Cloning '" + sourceJob + "' into '" + clonedJob + "' via Copy From...");
            app.newItem().copyExistingItem(clonedJob, sourceJob);
            app.jobConfig().clickSave();

            app.verify().titleContains(clonedJob);
            app.verify().jobExistsViaApi(clonedJob);
        } finally {
            app.api().deleteJob(sourceJob);
            app.api().deleteJob(clonedJob);
        }
    }
}
