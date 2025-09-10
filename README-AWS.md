# AWS デプロイガイド

## 概要

このプロジェクトは、AWS CDKを使用してAIチャットアプリケーションをAWS上にデプロイします。

### アーキテクチャ
- **APサーバ**: Amazon ECS + AWS Fargate
- **ロードバランサ**: Application Load Balancer (ALB)
- **ネットワーク**: VPC（2つのAZ、1つのNATゲートウェイ）

## 前提条件

1. AWS CLI がインストール・設定済み
2. Node.js (v18以上) がインストール済み
3. Docker がインストール済み
4. AWS CDK CLI がインストール済み: `npm install -g aws-cdk`

## SSL証明書の準備

HTTPS接続のため、事前にSSL証明書を準備してください：

1. AWS Certificate Manager (ACM) でSSL証明書を作成
  - 参考
    - [コンソールで作成した ACM 証明書を、AWS CDK で作成した ALB に適用してカスタムドメインで接続してみた \| DevelopersIO](https://dev.classmethod.jp/articles/using-aws-cdk-to-attach-console-created-acm-certificate-to-alb-for-custom-domain/)
2. 証明書のARNをメモしておく

## デプロイ手順

### 1. 証明書ARNの設定

- `cdk/cdk.json` に証明書ARNを設定する：
```json
{
  "app": "npx ts-node bin/my-app.ts",
  "context": {
    "certificateArn": "arn:aws:acm:region:account:certificate/your-cert-id",
    "region": "ap-northeast-1"
  }
}
```

- もしくはデプロイ時にコンテキストで指定する：

```bash
cd cdk
npx cdk deploy -c certificateArn=arn:aws:acm:region:account:certificate/your-cert-id
```

### 2. 自動デプロイ

```bash
./deploy.sh
```

### 3. 手動デプロイ

```bash
cd cdk
npm install
npm run build
npx cdk bootstrap  # 初回のみ
npx cdk deploy
```

## 設定のカスタマイズ

### リソース設定の変更

`cdk/lib/ai-chat-stack.ts` で以下を調整可能：

- CPU/メモリ: `memoryLimitMiB`, `cpu`
- インスタンス数: `desiredCount`
- ログ保持期間: `retention`

### 環境変数の追加

コンテナの環境変数は `taskDefinition.addContainer()` の `environment` で設定：

```typescript
environment: {
  SERVER_PORT: '8080',
  AWS_REGION: 'us-east-1',
  // 追加の環境変数
},
```

## 削除

```bash
cd cdk
npx cdk destroy
```

## トラブルシューティング

### よくある問題

1. **証明書エラー**: 証明書ARNが正しく設定されているか確認
2. **Dockerビルドエラー**: `app/` ディレクトリでMavenビルドが成功するか確認
3. **権限エラー**: AWS CLIの認証情報とIAM権限を確認

### ログの確認

CloudWatch Logsでアプリケーションログを確認できます：
- ロググループ名: `/aws/ecs/ai-chat`