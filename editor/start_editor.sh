#!/bin/bash
# Just Beat It Note Editor - Launch Script
# ブラウザでエディタを開くためのローカルサーバーを起動します

cd "$(dirname "$0")"

echo "🥁 Just Beat It Note Editor を起動しています..."
echo "📂 ディレクトリ: $(pwd)"
echo ""
echo "ブラウザで http://localhost:8080 を開いてください"
echo "終了するには Ctrl+C を押してください"
echo ""

# Check if Python 3 is available
if command -v python3 &> /dev/null; then
    python3 -m http.server 8080
elif command -v python &> /dev/null; then
    python -m http.server 8080
else
    echo "❌ Python が見つかりません。Python 3 をインストールしてください。"
    exit 1
fi
