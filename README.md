# COMP303-Group5_Project - Online Marketplace Management System



This repository contains the source code for our Microservices-based application.



Each microservice is maintained as an independent project within this repository. Developers are expected to follow the directory structure and setup instructions below to ensure consistency and avoid integration issues.



--------------------------------------


## 1. Project Overview

This project involves designing and developing a microservices-based **Online Marketplace Management System** that allows sellers to manage products and customers to browse products and place orders.

The system consists of two Spring Boot microservices, a Netflix Eureka Discovery Server, and a React Frontend application.

The application uses the following technologies:

- **Spring Boot:** Backend application and API Gateway development.
- **Spring WebFlux:** Reactive REST API implementation.
- **MongoDB:** Database management and data persistence.
- **Thymeleaf:** Server-side presentation layer for the marketplace application.
- **React + Vite:** Client-side frontend development.
- **Spring Security:** Authentication and application security.
- **Netflix Eureka:** Service registration and discovery.
- **Postman:** API testing.
- **Unit Testing Tools:** Testing individual application components.

The objective is to develop a distributed application that demonstrates microservices architecture, reactive programming, service discovery, REST API integration, database management, frontend development, and application security.

The entire system must undergo comprehensive testing, including API testing with Postman and unit testing, to ensure functionality, reliability, and overall quality.


--------------------------------------

## 2. System Architecture

The application consists of four independent projects:

1. EurekaServer – Service Discovery Server
2. Microservice1 – Online Marketplace Management System
3. Microservice2 – REST API Gateway
4. ReactFrontend – React Frontend

### Architecture Overview

```text
                    USERS
                      |
             +--------+--------+
             |                 |
             v                 v
      +--------------+  +----------------+
      | Microservice1|  | ReactFrontend |
      | Thymeleaf UI |  | React UI       |
      +--------------+  +----------------+
             |                 |
             |                 | HTTP Requests
             |                 |
             |                 v
             |          +--------------+
             |          | Microservice2|
             |          | REST API     |
             |          | Gateway      |
             |          +--------------+
             |                 |
             |                 | WebClient
             |                 |
             |                 v
             +-------->+--------------+
                       | Microservice1|
                       | Reactive REST|
                       | APIs         |
                       +--------------+
                              |
                              v
                           MongoDB


                 +----------------------+
                 |      EurekaServer    |
                 |   Service Discovery  |
                 +----------------------+
                     ^             ^
                     |             |
                  Registers     Registers
                     |             |
                Microservice1  Microservice2
```

### Communication Flow

**Microservice1 – Thymeleaf Interface**

- Provides a server-side web interface for managing marketplace information.
- Communicates directly with Microservice1's application services and database.
- Does not need to access the API Gateway for its own server-side operations.

**ReactFrontend – React Frontend Application**

- Provides a client-side interface for customers and sellers.
- Sends HTTP requests to Microservice2.
- Does not communicate directly with Microservice1's REST APIs.

**Microservice2 – REST API Gateway**

- Receives HTTP requests from the ReactFrontend.
- Uses WebClient to consume the REST APIs provided by Microservice1.
- Forwards GET, POST, PUT, and DELETE requests.
- Returns appropriate responses to the ReactFrontend.
- Handles communication errors and unavailable services.

**Microservice1 – Marketplace Service**

- Provides reactive REST APIs for sellers, products, customers, and orders.
- Manages the main application business logic.
- Stores and retrieves marketplace information using Reactive MongoDB.
- Provides a Thymeleaf-based web interface.

**EurekaServer – Service Discovery**

- Allows Microservice1 and Microservice2 to register with the discovery server.
- Provides service discovery functionality.
- Helps Microservice2 locate Microservice1.

### Example Request Flow

When a customer views products using the ReactFrontend:

1. The customer opens ReactFrontend.
2. React sends an HTTP GET request to Microservice2.
3. Microservice2 receives the request.
4. Microservice2 uses WebClient to request the products from Microservice1.
5. Microservice1 retrieves the products from MongoDB using ReactiveMongoRepository.
6. Microservice1 returns the response to Microservice2.
7. Microservice2 forwards the response to React.
8. React displays the products to the customer.


--------------------------------------


## 1. Project Structure



The repository must follow this exact directory structure:


```text
COMP303-Group5_Project/
│
├── .gitignore
├── README.md
│
├── EurekaServer/
│   ├── .project
│   ├── .classpath
│   ├── src/
│   ├── pom.xml
│   |── ...
|
├── Microservice1/
│   ├── .project
│   ├── .classpath
│   ├── src/
│   ├── pom.xml
│   |── ...
│
├── Microservice2/
│   ├── .project
│   ├── .classpath
│   ├── src/
│   ├── pom.xml
│   |── ...
│
|── ReactFrontend/
   ├── public/
   ├── src/
   ├── package.json
   ├── package-lock.json
   |── ...
```


### Microservice Assignments


```text
|Directory           |Project                           |Technology         |IDE                  |
---------------------------------------------------------------------------------------------------
|EurekaServer/       |Netfilx Eureka Discovery Server   |Java Spring Boot   |Eclipse IDE          |
|Microservice1/      |Online Marketplace Management     |Java Spring Boot   |Eclipse IDE          |
|Microservice2/      |Rest API Gateway                  |Java Spring Boot   |Eclipse IDE          |
|ReactFrontend/      |React Application                 |React + Vite       |Visual Studio Code   |
```




### Project Responsibilities


**EurekaServer - Service Discovery**

- Implements the Netflix Eureka Discovery Server.

- Acts as the service registry for the application.

- Allows registered services to discover and communicate with one another.

- Supports service discovery for the API Gateway and backend application.



**Microservice 1 – Spring Boot**

- Implements the main marketplace functionality.

- Provides product management for sellers.

- Allows customers to browse products and place orders.

- Uses Spring Boot and Spring WebFlux to implement reactive REST APIs.

- Uses MongoDB for data persistence.

- Uses Thymeleaf to develop the server-side presentation layer.

- Implements Spring Security for authentication and authorization.

- Registers with EurekaServer for service discovery.

- Provides the backend API endpoints accessed through Microservice2.




**Microservice 2 – REST API Gateway**

- Implements the REST API Gateway using Spring Boot.

- Acts as the central API entry point for frontend applications.

- Receives HTTP requests from both Microservice1's Thymeleaf interface and ReactFrontend's React interface.

- Routes incoming API requests to the appropriate Microservice1 endpoints.

- Uses EurekaServer for service discovery where appropriate.

- Prevents frontend applications from needing to communicate directly with backend API endpoints.




**React Frontend – ReactFrontend**

- Implements the client-side user interface using React and Vite.

- Provides an alternative interface for customers and sellers.

- Sends HTTP requests to Microservice2.

- Displays data received through the API Gateway.

- Does not communicate directly with Microservice1's backend API endpoints.





--------------------------------------





## 2. General Repository Rules



All developers must follow these rules:



1. Clone the existing GitHub repository before starting development.

2. Do not initialize another Git repository using "git init".

3. Do not create another ".git" directory inside your assigned microservice.

4. Create your project directly inside your assigned directory.

5. Do not create unnecessary nested project folders.

6. Do not rename or modify the root directories.

7. Do not modify another developer's microservice without prior coordination.

8. Keep the existing root ".gitignore" file.

9. Do not commit generated files, dependencies, or personal environment configurations.

10. Commit and push only your assigned project's changes unless otherwise agreed.






--------------------------------------







# 3. Development Setup Instructions



## A. Microservice 1 – Spring Boot (Eclipse IDE)



**Assigned directory: "Microservice1/"**



### Step 1: Clone the repository



Clone the existing repository using Eclipse:

1. Open Eclipse IDE.

2. Navigate to "File > Import".

3. Select "Git > Projects from Git".

4. Choose "Clone URI".

5. Enter the GitHub repository URL.

6. Select the "main" branch.

7. Choose your local destination directory.

8. Finish cloning.





### Step 2: Create the Spring Boot project

1. Open Spring Tools or the Spring Initializr integration available in Eclipse.

2. Create a new Spring Boot project.

3. Set the project name to 'Microservice1'.

4. Choose the appropriate Java version and project dependencies.

5. Set the project location to the 'Microservice1' directory inside the cloned repository.


**Required project location:**

COMP303-Group5_Project/Microservice1/


IMPORTANT:

- Do not use the default Eclipse workspace location.

- Do not create the project outside the cloned repository.

- Do not create an additional "Microservice1" folder inside the existing "Microservice1" directory.





### Step 3: Verify the project structure



Your project should look similar to:


```text
COMP303-Group5_Project/
│
└── Microservice1/
   ├── src/
   │   ├── .project
   │   ├── .classpath   
   │   ├── main/   
   │   |── test/   
   ├── pom.xml
   |── ...
```



--------------------------------------





## B. Microservice 2 – REST API Gateway (Eclipse IDE)



**Assigned directory: "   Microservice2/"**





### Step 1: Clone the repository



Follow the same cloning instructions provided for Microservice 1.



If you have already cloned the repository, do not clone it again into another directory unless necessary.



### Step 2: Create the Spring Boot project

1. Open Eclipse IDE.

2. Create a new Spring Boot project.

3. Set the project name to "   Microservice2".

4. Select the appropriate dependencies for the API Gateway implementation.

5. Set the project location to the existing "Microservice2/" directory inside the cloned repository.

6. Ensure that the generated project files are inside "Microservice2/".
7. 
8. Configure the Gateway routes to forward requests to Microservice1.



**Required project location:**





COMP303-Group5_Project/   Microservice2/





### Step 3: Verify the project structure

```text
COMP303-Group5_Project/
│
|── Microservice2/
   ├── src/
   │   ├── .project
   │   ├── .classpath   
   │   ├── main/   
   │   |── test/   
   ├── pom.xml   
   |── ...
```




IMPORTANT:

- This project is the REST API Gateway.

- It must remain separate from Microservice 1.

- Do not place its source code inside the "Microservice1" directory.

- Do not create another Git repository.



--------------------------------------



## C. React Frontend – ReactFrontend (Visual Studio Code)



**Assigned directory: "ReactFrontend/"**



### Step 1: Clone the repository

1. Open Visual Studio Code.

2. Press "Ctrl + Shift + P".

3. Search for "Git: Clone".

4. Paste the GitHub repository URL.

5. Select a local destination.

6. Open the cloned "COMP303-Group5_Project" folder in VS Code.



Alternatively, use the terminal:

git clone https://github.com/e-trilles-gh/COMP303-Group5_Project.git





### Step 2: Verify your working directory

Open the VS Code integrated terminal.



Make sure you are inside the root repository directory:

cd COMP303-Group5_Project/





### Step 3: Create the React project

Execute:

npm create vite@latest ReactFrontend -- --template react



This creates the React application directly inside the "ReactFrontend" directory.



IMPORTANT:

- Run this command from the root "COMP303-Group5_Project" directory.

- Do not execute it from inside another "ReactFrontend" directory.

- Do not create a separate Git repository for the frontend.



### Step 4: Install dependencies

Navigate into the project:

cd ReactFrontend




Install the dependencies:

npm install




Start the development server:

npm run dev





### Step 5: Verify the project structure

```text
COMP303-Group5_Project/
│
|── ReactFrontend/
   ├── public/   
   ├── src/   
   ├── package.json   
   ├── package-lock.json   
   ├── index.html   
   |── vite.config.js
```




IMPORTANT:

- Run the Vite creation command from the repository root.

- Do not run it inside an already existing `ReactFrontend/` directory.

- Do not upload "node\_modules/".

- Do not upload the generated "dist/" folder.

- Always include "package.json" and "package-lock.json" in your commits.



--------------------------------------


# 4. Eclipse Project Configuration

All Eclipse project configuration files must be stored inside their corresponding project directories.

For example:

```text
EurekaServer/
├── .project
├── .classpath
├── .settings/
├── pom.xml
|── src/
```

The same structure applies to `Microservice1/` and `Microservice2/`.

**Important rules:**

- Do not store `.project` or `.classpath` in the repository root.
- Do not ignore `.project` or `.classpath` in `.gitignore`.
- Shared `.settings/` configurations may be committed when needed.
- Do not commit Eclipse workspace metadata such as `.metadata/`.

If Eclipse creates project configuration files outside the assigned project directory, correct the project location before committing.


--------------------------------------



# 5. Git Workflow

All developers must follow the same Git workflow to avoid conflicts and maintain a consistent repository.

### Step 1: Get the latest changes

Before starting development, update your local `main` branch:

git switch main

git pull origin main



If you have uncommitted changes, commit or stash them before switching branches.

### Step 2: Switch to your assigned development branch

Each developer must work on their assigned branch.

```text
|Project           | Branch                  |
----------------------------------------------
|EurekaServer      |`feature/eureka-server`  |
|Microservice 1    |`feature/microservice1` 	|
|Microservice 2    |`feature/microservice2` 	|
|React Frontend    |`feature/ReactFrontend` 	|
```

If you are creating your branch for the first time:

git switch -c feature/microservice1


Replace the branch name with your assigned branch.

If the branch already exists locally:

git switch feature/microservice1


If the branch exists on GitHub but not on your computer:

git switch --track origin/feature/microservice1


### Step 3: Stage your changes

Only stage the files belonging to your assigned project.

For example:

**EurekaServer:**

git add EurekaServer/


**Microservice 1:**

git add Microservice1/


**Microservice 2:**

git add Microservice2/


**React Frontend:**

git add ReactFrontend/



### Step 4: Commit your changes

Use descriptive commit messages.

git commit -m "Implement initial Microservice 1 functionality"



### Step 5: Push your branch

git push -u origin feature/microservice1



Replace the branch name with your assigned branch.

For subsequent pushes, you can simply use:

git push



### Step 6: Create a Pull Request

1. Open the GitHub repository.
2. Navigate to the Pull Requests tab.
3. Select New Pull Request.
4. Choose your development branch as the source.
5. Choose `main` as the destination.
6. Review the changes and create the Pull Request.
7. Wait for review and approval before merging.



### Step 7: Update your development branch

When changes from other developers have been merged into `main`, update your feature branch:

git switch main
git pull origin main

git switch feature/microservice1
git merge main



Resolve any merge conflicts before continuing development.

**Important:** Do not push directly to `main`. All project changes should be submitted through Pull Requests unless the team explicitly agrees otherwise.



--------------------------------------



# 6. Files That Must Not Be Committed



The root ".gitignore" handles files that should not be uploaded.



Examples:



**Java / Maven**

- "target/"

- "*.class"



**React / Node.js**

- "node\_modules/"

- "dist/"

- "npm-debug.log\*"



**Environment and sensitive files**

- ".env"

- ".env.local"

- Other files containing passwords, API keys, or credentials.



Do not remove or modify the root ".gitignore" without discussing it with the team.



--------------------------------------



# 7. Final Reminders



Before pushing your changes, verify the following:



- Your project is inside the correct root directory.

- Your project folder name matches its assigned microservice.

- You did not accidentally create duplicate nested folders.

- You did not create another ".git" directory.

- Eclipse configuration files are inside their respective project directories.

- You did not commit generated dependencies or build files.

- You are pushing to your assigned development branch.

- Your changes have been tested before creating a Pull Request.



**REMEMBER:**



ONE GitHub repository.  

THREE independent projects.  

THREE assigned development directories.  

ONE ".git" folder at the root.



Keep the repository structure consistent throughout development.

