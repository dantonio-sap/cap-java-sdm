# Instructions for using SDM Client Wrapper

1. Add cds-feature-attachments library
    <!-- CAP Feature Attachments -->
    <dependency>
        <groupId>com.sap.cds</groupId>
        <artifactId>cds-feature-attachments</artifactId>
        <version>${latest-version}</version>
    </dependency>

2. Add /com/sam/documentmanager/client folder inside your application's /src/main/java folder
3. Update /srv/pom.xml to include additional dependencies

    <!-- Jackson for JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>${jackson.version}</version>
    </dependency>

    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-core</artifactId>
        <version>${jackson.version}</version>
    </dependency>

    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-annotations</artifactId>
        <version>${jackson.version}</version>
    </dependency>

4.  Set versions in pom.xml

	<properties>
		<cap-attachments.version>1.3.0</cap-attachments.version>
		<jackson.version>2.19.4</jackson.version>
	</properties>