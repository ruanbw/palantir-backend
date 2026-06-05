#!/bin/bash
# 会员优化脚本
# 用法: ./optimize.sh <次数> <用户名> <密码> [基础URL]
# 示例: ./optimize.sh 10 member01 password123 http://localhost:18000

set -e

COUNT=${1:?"用法: $0 <次数> <用户名> <密码> [基础URL]"}
USERNAME=${2:?"请提供用户名"}
PASSWORD=${3:?"请提供密码"}
BASE_URL=${4:-"http://localhost:18000"}

# 登录获取token
echo ">>> 正在登录: $USERNAME"
LOGIN_RESP=$(curl -s -X POST "$BASE_URL/member-auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"$USERNAME\",\"password\":\"$PASSWORD\"}")

TOKEN_NAME=$(echo "$LOGIN_RESP" | grep -o '"tokenName":"[^"]*"' | head -1 | sed 's/"tokenName":"//;s/"//')
TOKEN_VALUE=$(echo "$LOGIN_RESP" | grep -o '"accessToken":"[^"]*"' | head -1 | sed 's/"accessToken":"//;s/"//')

if [ -z "$TOKEN_VALUE" ]; then
  echo "登录失败: $LOGIN_RESP"
  exit 1
fi

echo "登录成功, token: ${TOKEN_NAME}=${TOKEN_VALUE}"

SUCCESS=0
FAIL=0

for i in $(seq 1 "$COUNT"); do
  echo ""
  echo "=== 第 $i/$COUNT 次优化 ==="

  # 创建优化
  CREATE_RESP=$(curl -s -X POST "$BASE_URL/member/optimization/create" \
    -H "Content-Type: application/json" \
    -H "$TOKEN_NAME: $TOKEN_VALUE")

  CODE=$(echo "$CREATE_RESP" | grep -o '"code":[0-9]*' | head -1 | sed 's/"code"://')
  if [ "$CODE" != "200" ]; then
    MSG=$(echo "$CREATE_RESP" | grep -o '"msg":"[^"]*"' | head -1 | sed 's/"msg":"//;s/"//')
    echo "创建优化失败: $MSG"
    FAIL=$((FAIL + 1))
    continue
  fi

  OPT_ID=$(echo "$CREATE_RESP" | grep -o '"id":[0-9]*' | head -1 | sed 's/"id"://')
  PRODUCT=$(echo "$CREATE_RESP" | grep -o '"productName":"[^"]*"' | head -1 | sed 's/"productName":"//;s/"//')
  PRICE=$(echo "$CREATE_RESP" | grep -o '"productPrice":[0-9.]*' | head -1 | sed 's/"productPrice"://')
  PROFIT=$(echo "$CREATE_RESP" | grep -o '"profit":[0-9.]*' | head -1 | sed 's/"profit"://')

  echo "创建成功: 商品=$PRODUCT, 价格=$PRICE, 利润=$PROFIT, ID=$OPT_ID"

  sleep 1

  # 提交优化
  SUBMIT_RESP=$(curl -s -X POST "$BASE_URL/member/optimization/submit" \
    -H "Content-Type: application/json" \
    -H "$TOKEN_NAME: $TOKEN_VALUE" \
    -d "{\"optimizationId\":$OPT_ID}")

  S_CODE=$(echo "$SUBMIT_RESP" | grep -o '"code":[0-9]*' | head -1 | sed 's/"code"://')
  if [ "$S_CODE" != "200" ]; then
    MSG=$(echo "$SUBMIT_RESP" | grep -o '"msg":"[^"]*"' | head -1 | sed 's/"msg":"//;s/"//')
    echo "提交优化失败: $MSG"
    FAIL=$((FAIL + 1))
    continue
  fi

  NEW_BALANCE=$(echo "$SUBMIT_RESP" | grep -o '"newBalance":[0-9.]*' | head -1 | sed 's/"newBalance"://')
  echo "提交成功, 余额=$NEW_BALANCE"
  SUCCESS=$((SUCCESS + 1))
done

echo ""
echo "============================"
echo "完成: 成功 $SUCCESS, 失败 $FAIL, 共 $COUNT 次"
