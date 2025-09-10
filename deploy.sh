#!/bin/bash

# デプロイスクリプト
set -e

echo "=== AI Chat Application デプロイ開始 ==="

# CDKディレクトリに移動
cd cdk

# 依存関係のインストール
echo "CDK依存関係をインストール中..."
npm install

# TypeScriptコンパイル
echo "TypeScriptをコンパイル中..."
npm run build

# CDKブートストラップ（初回のみ必要）
echo "CDKブートストラップを確認中..."
npx cdk bootstrap

# CDKデプロイ
echo "CDKスタックをデプロイ中..."
npx cdk deploy --require-approval never

echo "=== デプロイ完了 ==="
echo "ALBのDNS名を確認してアクセスしてください。"