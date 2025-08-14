IntelliQuery: AI-Powered Enterprise Q&A Platform
IntelliQuery is a Spring Boot application that uses a Large Language Model (LLM) to answer questions based on ingested PDF documents. It leverages the Retrieval-Augmented Generation (RAG) pattern to provide context-aware responses.

Features
RAG Pipeline: Ingests PDF documents, creates vector embeddings, and stores them in a vector database.

AI-Powered Chat: Uses a local LLM (via Ollama) to answer questions, using the ingested documents as context.

Secure API: Built with Spring Security, using JWT for token-based authentication.

RESTful Endpoints: Provides clear API endpoints for user registration, login, and chat.

Prerequisites
Before you begin, ensure you have the following installed on your system:

Java 17 or later

Apache Maven

Docker and Docker Compose

Getting Started
Follow these steps to get the application running locally.

1. Clone the Repository
git clone <your-repository-url>
cd intelliquery

2. Set Up the MySQL Database
Ensure you have a MySQL server running. Create a new database for the application.

CREATE DATABASE intelliquery;

3. Start Dependent Services
This project requires two background services: ChromaDB for the vector store and Ollama for the local LLM. Both are run using Docker.

Start ChromaDB (the version compatible with Spring AI 0.8.1):

docker run -p 8000:8000 ghcr.io/chroma-core/chroma:0.4.15

Start Ollama Server:

docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama

Download the Ollama Models: After the server starts, you must pull the models the application needs.

# Pull the chat model
docker exec -it ollama ollama pull llama3

# Pull the embedding model
docker exec -it ollama ollama pull nomic-embed-text

4. Configure the Application
Open the src/main/resources/application.properties file and update the MySQL database credentials:

spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

5. Add PDFs for Ingestion
Place any PDF files you want the AI to learn from into the src/main/resources/docs/ directory.

6. Run the Application
You can now start the Spring Boot application using Maven:

mvn spring-boot:run

The application will start on http://localhost:8080. On the first run, the DataInitializer will create a default user (admin/password) and ingest any PDFs found in the docs folder.

API Usage
You can interact with the API using a tool like Postman or curl.

1. Register a New User (Optional)
Send a POST request to create a new user.

Endpoint: POST /api/auth/register
Body:

{
  "username": "newuser",
  "password": "password123"
}

2. Log In to Get a JWT Token
Send a POST request with a user's credentials to get an authentication token.

Endpoint: POST /api/auth/login
Body:

{
  "username": "admin",
  "password": "password"
}
