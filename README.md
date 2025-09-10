# AIチャットアプリケーション

## 1. 概要

このプロジェクトは、Spring BootとVaadinをベースにしたWebベースのAIチャットアプリケーションです。
バックエンドはAmazon Bedrockと連携し、指定されたナレッジベースを活用してRAG(Retrieval Augmented Generation)による応答を生成します。

### 主な機能
- ID/Passwordによるログイン認証
- AIとのリアルタイムチャット
- チャット履歴の表示とクリア
- ログアウト

## 2. アーキテクチャ

このアプリケーションは、以下のコンポーネントで構成されています。

```
+----------------+      +-------------------------+      +-----------------------+
|   ユーザー      | <=>  |   Vaadin (Frontend)     | <=>  |  Spring Boot (Backend)| 
+----------------+      |                         |      |                       |
                      | - LoginView.java        |      | - BedrockService.java |
                      | - MainChatView.java     |      | - SecurityConfig.java |
                      +-------------------------+      +-----------+-----------+
                                                                   |
                                                                   v
                                                         +-----------+-----------+
                                                         |   Amazon Bedrock      |
                                                         | - Knowledge Base (RAG)|
                                                         | - Claude 3 Haiku      |
                                                         +-----------------------+
```

## 3. ファイル構成

```
/home/takahira/src/spring-ai-chat-06/
├── pom.xml                   # プロジェクトの依存関係とビルド設定
├── frontend/                 # フロントエンド関連ファイル
│   └── index.html
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/aichat/
│       │       ├── Application.java        # Spring Boot起動クラス
│       │       ├── ai/
│       │       │   └── BedrockService.java # Bedrock API連携サービス
│       │       ├── security/
│       │       │   └── SecurityConfig.java # Spring Security設定
│       │       └── ui/
│       │           ├── LoginView.java      # ログイン画面
│       │           └── MainChatView.java   # チャット画面
│       └── resources/
│           └── application.properties    # AWS設定、ナレッジベースIDなど
└── README.md                 # このファイル
```

## 4. 実行方法

### 4.1. 前提条件
- Java 17
- Apache Maven
- AWSアカウントおよび、Bedrockのナレッジベースが作成済みであること

### 4.2. 設定

1. `src/main/resources/application.properties.template`ファイルをコピーして
   `src/main/resources/application.properties`ファイルを作成します。
2. `src/main/resources/application.properties`ファイルを開きます。
3. 以下のプレースホルダーを実際の値に書き換えます。
   - `<USERNAME>` : テスト用ユーザ
   - `<PASSWORD>` : テスト用パスワード
   - `<YOUR_ACCESS_KEY_ID>`: AWSアクセスキーID
   - `<YOUR_SECRET_ACCESS_KEY>`: AWSシークレットアクセスキー
   - `<YOUR_KNOWLEDGE_BASE_ID>`: Amazon Bedrock ナレッジベースのID

   **リージョンについて**
   デフォルトは `us-east-1` です。異なるリージョンを使用する場合は `aws.region` の値を変更してください。

### 4.3. アプリケーションの起動

プロジェクトのルートディレクトリで、以下のコマンドを実行します。

```bash
mvn spring-boot:run
```

アプリケーションが起動したら、Webブラウザで `http://localhost:8080` にアクセスしてください。

### 4.4. ログイン

以下の認証情報でログインできます。
- **ユーザー名:** `user`
- **パスワード:** `password`

### 4.5. Docker Composeを使用した起動

DockerとDocker Composeがインストールされている環境では、`application.properties`に必要な設定を記述した後、プロジェクトのルートディレクトリで以下のコマンドを実行することでアプリケーションを起動できます。

```bash
docker-compose up -d --build
```

アプリケーションが起動したら、Webブラウザで `http://localhost:8080` にアクセスしてください。
