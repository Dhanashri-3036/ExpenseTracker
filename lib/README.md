# ExpenseTracker - Required JAR Libraries

Download these JARs and place them in this `lib/` folder.

## How to Download

### Option 1: Use NetBeans Built-in Libraries (Easiest)

1. Open NetBeans
2. Right-click project > **Properties** > **Libraries**
3. Click **Add Library**
4. Select **REST API** and **REST Library** (this adds Jersey JARs automatically)
5. Click **Add JAR/Folder** for MySQL Connector

### Option 2: Download Manually from Maven Central

Download each JAR from these URLs and place in this `lib/` folder:

| # | JAR File | Download Link |
|---|----------|--------------|
| 1 | `mysql-connector-java-8.0.33.jar` | https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.33/ |
| 2 | `jackson-databind-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.13.4/ |
| 3 | `jackson-core-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.13.4/ |
| 4 | `jackson-annotations-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.13.4/ |
| 5 | `jackson-jaxrs-base-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/jaxrs/jackson-jaxrs-base/2.13.4/ |
| 6 | `jackson-jaxrs-json-provider-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/jaxrs/jackson-jaxrs-json-provider/2.13.4/ |
| 7 | `jackson-module-jaxb-annotations-2.13.4.jar` | https://repo1.maven.org/maven2/com/fasterxml/jackson/module/jackson-module-jaxb-annotations/2.13.4/ |
| 8 | `jersey-media-json-jackson-2.35.jar` | https://repo1.maven.org/maven2/org/glassfish/jersey/media/jersey-media-json-jackson/2.35/ |

### Option 3: Copy from GlassFish/Payara Server

Jersey JARs are already inside your GlassFish installation:
```
glassfish/modules/jersey-common.jar
glassfish/modules/jersey-server.jar
glassfish/modules/jersey-container-servlet.jar
glassfish/modules/jersey-container-servlet-core.jar
glassfish/modules/jersey-client.jar
glassfish/modules/javax.ws.rs-api.jar
glassfish/modules/hk2-api.jar
glassfish/modules/hk2-locator.jar
glassfish/modules/hk2-utils.jar
glassfish/modules/jersey-hk2.jar
```

You still need to download **MySQL Connector** and **Jackson JARs** separately.

## After Downloading

1. Place all JARs in this `lib/` folder
2. In NetBeans: Right-click project > **Properties** > **Libraries**
3. Click **Add JAR/Folder** for each JAR in `lib/`
4. Click **OK**
5. Clean and Build the project
