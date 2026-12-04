package pages;

import org.openqa.selenium.By;

public class UserProfilePage extends BasePage {

    private static final By ADD_NEW_TOKEN_BUTTON = By.cssSelector("button.repeatable-add");
    private static final By TOKEN_NAME_INPUT = By.cssSelector("input[name='tokenName']");
    private static final By GENERATE_TOKEN_BUTTON = By.id("api-token-save-button");
    private static final By GENERATED_TOKEN_VALUE = By.cssSelector("span.new-token-value");

    public void openPeopleDirectory() {
        openRelativePath("asynchPeople/");
    }

    public void openUserProfile(String username) {
        openRelativePath("user/" + username + "/");
    }

    public void openUserSecurity(String username) {
        openRelativePath("user/" + username + "/security/");
    }

    public boolean isUserListedInPeople(String username) {
        return isElementPresent(By.cssSelector("a[href='/user/" + username + "/']"));
    }

    public String generateNewApiToken(String username, String tokenLabel) {
        openUserSecurity(username);
        click(ADD_NEW_TOKEN_BUTTON);
        type(TOKEN_NAME_INPUT, tokenLabel);
        click(GENERATE_TOKEN_BUTTON);
        return getNonEmptyText(GENERATED_TOKEN_VALUE);
    }
}
