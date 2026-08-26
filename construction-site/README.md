# BuildRight Construction — Website Skeleton

A minimal Spring Boot + Vaadin website for a construction company, with a
landing page and two sub-pages (Projects, Contact), running on embedded
Tomcat.

## Prerequisites (install once)

1. **Java 17+ (JDK)** — https://adoptium.net/
2. **Maven** — usually not needed separately; VS Code's Java tooling can
   run Maven for you, or install it from https://maven.apache.org/
3. **Node.js 18+** — Vaadin uses it during the build to compile frontend
   assets (theme/JS). https://nodejs.org/
4. **VS Code extensions**:
   - "Extension Pack for Java" (Microsoft)
   - "Spring Boot Extension Pack" (VMware)

## Opening the project

1. Unzip this project.
2. In VS Code: `File > Open Folder...` and select the `construction-site`
   folder (the one containing `pom.xml`).
3. Wait for the Java extension to finish importing the Maven project
   (check the bottom status bar).

## Running it

**Option A — VS Code UI**
Open `src/main/java/com/example/constructionsite/Application.java`,
click the "Run" ▶ button above the `main` method (or use the provided
`.vscode/launch.json` config via the Run and Debug panel).

**Option B — Terminal**
```bash
mvn spring-boot:run
```

The first run will take a little longer since Vaadin/Maven download
frontend dependencies. Once it's up, open:

http://localhost:8080

You should land on the Welcome page, with "Projects" and "Contact" in the
navigation bar.

## Project structure

```
construction-site/
├── pom.xml                                   Maven build file (dependencies, Tomcat, Vaadin)
├── src/main/java/com/example/constructionsite/
│   ├── Application.java                      Spring Boot entry point, sets the theme
│   ├── MainLayout.java                       Shared header/logo/navigation shell
│   ├── WelcomeView.java                      Landing page ("/")
│   ├── ProjectsView.java                     Sub-page ("/projects")
│   └── ContactView.java                      Sub-page ("/contact")
├── src/main/resources/
│   ├── application.properties                Server port, dev settings
│   └── META-INF/resources/images/logo.svg    Placeholder logo (swap this file out)
├── src/main/frontend/themes/constructiontheme/
│   ├── styles.css                            All custom colors/layout CSS
│   └── theme.json                            Which base Lumo style modules to load
└── .vscode/launch.json                       Lets VS Code run Application.java directly
```

## Swapping in your real logo

Replace `src/main/resources/META-INF/resources/images/logo.svg` with your
own file. If you use a `.png` or `.jpg` instead, update the two `Image(...)`
calls in `MainLayout.java` and `WelcomeView.java` to point at the new
filename.

## Next steps

- Fill `ProjectsView.java` with real project data (ideally from a
  database via a Spring `@Repository`/`@Service`, instead of the
  hardcoded cards).
- Wire `ContactView.java`'s submit button to an email service or a
  database table instead of just showing a notification.
- Add more pages by copying the pattern in `ProjectsView.java`
  (a class with `@Route(value = "your-path", layout = MainLayout.class)`)
  and adding a `RouterLink` for it in `MainLayout.java`.
