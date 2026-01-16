# RunTracker Android App

Aplicativo Android nativo desenvolvido em **Kotlin**, que utiliza **sensores do dispositivo** para monitorar corridas, incluindo **bússola (orientação)** e **movimento**, além de contar com um sistema completo de **autenticação de usuários** (cadastro, login, perfil e logout) com persistência local.

---

## Visão Geral

Este projeto foi desenvolvido como trabalho final da disciplina, com o objetivo de demonstrar o uso prático de **sensores no Android**, integração entre múltiplas telas, persistência local de dados e organização de código seguindo boas práticas de desenvolvimento mobile.

O aplicativo permite que o usuário **inicie corridas**, visualize a **direção do dispositivo em tempo real**, acompanhe **tempo e distância**, e consulte o **histórico detalhado de corridas realizadas**.

---

## Funcionalidades

* Cadastro de usuários
* Login de usuários
* Autenticação com persistência local
* Bússola em tempo real indicando a direção do dispositivo
* Início e finalização de corridas
* Contagem de:

  * Tempo total da corrida
  * Distância total percorrida
  * Distância percorrida em cada direção (Norte, Sul, Leste, Oeste)
* Listagem de corridas realizadas
* Visualização de detalhes de cada corrida
* Exclusão de corridas
* Perfil do usuário com histórico de atividades
* Logout

---

## Sensores Utilizados

### Sensor de Orientação (Bússola)

Utilizado para identificar a direção para a qual o dispositivo está apontando em tempo real durante a corrida.

### Sensor de Movimento

Utilizado para detectar deslocamento do usuário e auxiliar no cálculo de distância percorrida durante a corrida.

Esses sensores trabalham em conjunto para fornecer informações precisas sobre **direção e movimentação**.

---

## Tecnologias Utilizadas

* **Kotlin** – Linguagem principal
* **Android SDK** – Desenvolvimento nativo
* **Sensores do Android (SensorManager)** – Orientação e movimento
* **SQLite** – Persistência local de usuários e corridas
* **Material Design** – Interface moderna e padronizada
* **RecyclerView** – Listagem das corridas
* **CardView** – Exibição visual das corridas em cards

---

## Arquitetura

* Estrutura baseada em **Activities**
* Separação de responsabilidades:

  * `Adapters` → Adaptadores de listas (RecyclerView)
  * `DataBase` → Acesso e persistência local de dados
  * `Managers` → Regras de negócio e controle de dados
  * `Models` → Modelos de dados
  * `Pages` → Telas da aplicação
* Gerenciamento de autenticação via `AuthManager`
* Gerenciamento das corridas via `RunManager`

---

## Estrutura do Projeto

```text
manifests
│   └── AndroidManifest.xml
kotlin+java.com.example.myapplication/
├── Adapters/
│   └── RunAdapter.kt
├── DataBase/
│   └── DatabaseHelper.kt
├── Managers/
│   ├── AuthManager.kt
│   └── RunManager.kt
├── Models/
│   ├── CoordinateResponse.kt
│   ├── RunResponse.kt
│   └── UserResponse.kt
├── Pages/
│   ├── LoginActivity.kt
│   ├── MainActivity.kt
│   ├── ProfileActivity.kt
│   └── RunDetailActivity.kt
```

---

## Telas do Aplicativo

### LoginActivity

* Cadastro de usuários
* Login de usuários
* Validação de credenciais

### MainActivity

* Exibição da bússola em tempo real
* Indicação da direção do dispositivo
* Início e finalização da corrida
* Contagem de tempo e distância

### ProfileActivity

* Exibição dos dados do usuário
* Listagem das corridas realizadas
* Cada corrida apresentada em formato de card

### RunDetailActivity

* Exibição detalhada da corrida selecionada
* Informações de tempo, distância e direções
* Opção de exclusão da corrida

---

## Requisitos Pedidos

* Uso de **dois sensores distintos**

---

## Como Executar o Projeto

1. Clone o repositório:
   [https://github.com/RobertoSergio/AT05-Biblioteca-POC.git](https://github.com/RobertoSergio/AT05-Biblioteca-POC.git)
2. Abra o projeto no Android Studio
3. Aguarde a sincronização do Gradle
4. Execute o aplicativo em um emulador ou dispositivo físico (preferencialmente um smartphone com sensores disponíveis)

---

## Observações

Para melhor funcionamento da bússola e da detecção de movimento, recomenda-se a execução do aplicativo em um **dispositivo físico**.

---
