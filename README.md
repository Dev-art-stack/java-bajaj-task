# BFHL Qualifier 1 — JAVA (Spring Boot, WebClient)

This repository is a complete, ready-to-run solution scaffold for the **Bajaj Finserv Health | Qualifier 1 | JAVA** task.

## What it does

1. On startup, calls `POST https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` with your details.
2. Logs the **webhook** URL and **accessToken** returned.
3. Decides your **SQL question link** from your `regNo`'s last two digits (odd → Q1, even → Q2).
4. Submits your `finalQuery` (SQL) to `POST https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA` with the token in the `Authorization` header.
5. Stores a local `submission.json` with everything sent/received for your records.

> The Google Drive links are embedded in code (including alternates), since the PDF sometimes introduces hyphenation artefacts.


## How to use

### 1) Configure

Edit `src/main/resources/application.yml`:

```yaml
student:
  name: "Your Real Name"
  regNo: "REG12347"
  email: "your.email@example.com"
  finalQuery: "SELECT 1"   # <-- paste your solved SQL here
```

> The app **won't submit** unless `finalQuery` is non-empty; it will still generate the webhook so you can see your assigned question link in the logs.

### 2) Build

```bash
mvn clean package -DskipTests
```

This will create `target/bfhl-java-qualifier-1.0.0.jar`.

### 3) Run

```bash
java -jar target/bfhl-java-qualifier-1.0.0.jar
```

### 4) Verify

- Watch the logs for: generated webhook URL, `accessToken`, resolved question link, and submission status.
- Check `submission.json` in project root for a saved copy of your submission (timestamp, HTTP status, and server response snippet).

## Notes

- Uses **WebClient** (reactive) with sensible timeouts and 2MB in-memory buffer.
- If your `accessToken` already contains `Bearer ` prefix, it is kept as-is; otherwise it's sent raw per the problem statement.
- No controller/endpoint is exposed; everything runs in a `CommandLineRunner` on app startup.
- You can also wire `student.final-query` via an environment variable at runtime:
  - `java -jar target/bfhl-java-qualifier-1.0.0.jar --student.final-query="SELECT 1"`

## Project structure

```
bfhl-java-qualifier/
├─ pom.xml
├─ README.md
├─ src/main/java/com/bfhl/qualifier/
│  ├─ BfhlQualifierJavaApplication.java
│  ├─ WebClientConfig.java
│  ├─ StudentProperties.java
│  ├─ QualifierService.java
│  ├─ QuestionLinkResolver.java
├─ src/main/resources/
│  └─ application.yml
└─ src/test/java/com/bfhl/qualifier/
```

Good luck!
