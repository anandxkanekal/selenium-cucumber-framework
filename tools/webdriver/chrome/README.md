# Local ChromeDriver

Place the locally downloaded `chromedriver.exe` in this directory. Keep it out of source control; executable and archive files under `tools/webdriver` are ignored by Git.

Run the framework from the project root with:

```powershell
.\mvnw.cmd clean test -DchromeDriverPath=tools/webdriver/chrome/chromedriver.exe
```
