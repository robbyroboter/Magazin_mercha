# Introduction 
TODO: Give a short introduction of your project. Let this section explain the objectives or the motivation behind this project. 

# Getting Started
TODO: Guide users through getting your code up and running on their own system. In this section you can talk about:
1.	Installation process
2.	Software dependencies
3.	Latest releases
4.	API references

# Build and Test
TODO: Describe and show how to build your code and run the tests. 

# Contribute
TODO: Explain how other users and developers can contribute to make your code better. 

If you want to learn more about creating good readme files then refer the following [guidelines](https://docs.microsoft.com/en-us/azure/devops/repos/git/create-a-readme?view=azure-devops). You can also seek inspiration from the below readme files:
- [ASP.NET Core](https://github.com/aspnet/Home)
- [Visual Studio Code](https://github.com/Microsoft/vscode)
- [Chakra Core](https://github.com/Microsoft/ChakraCore)

## Локальный бэкенд для фронтенда

1. Укажите адрес фронтенда в `.env`:
   - `FRONTEND_ORIGIN=http://localhost:3000` (или ваш адрес dev-сервера фронта, например `http://localhost:5173`).
2. Поднимите стек бэкенда в Docker:
   - `docker compose up -d --build`
3. Во фронтенде используйте API Gateway как базовый URL:
   - `http://localhost:8080`

Примеры маршрутов через gateway:
- `http://localhost:8080/auth-service/**`
- `http://localhost:8080/user-service/**`
- `http://localhost:8080/product-service/**`

Swagger UI:
- `http://localhost:8080/swagger-ui.html`
