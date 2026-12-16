# ---------- Stage 1: building the app ----------
#start with a box that already has Java 21 and the tools to build Java apps and inside
#the box make a folder called/app and go into it.Copy the mavens files and the shopping list from my mac to this box
#go shopping download every library on the list.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline

#copies my actual code into the box.Turn all my code into one file called jar(my wholde app packed into a single runnable file).
#-DskipTests mean skip the test for now because no database exists inside this kitchen box
COPY src ./src
RUN ./mvnw package -DskipTests

# ---------- Stage 2: running the app ----------
#Starting a brand new smaller box that can only run Java, not build it
FROM eclipse-temurin:21-jre
WORKDIR /app
# reaches back into the kitchen box, take only finished .jar and name it app.jar
COPY --from=build /app/target/*.jar app.jar
#label this app listens on door 8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
