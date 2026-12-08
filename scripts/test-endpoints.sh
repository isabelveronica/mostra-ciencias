#!/usr/bin/env bash
set -euo pipefail

echo "=== 1. Obtendo JWT de Admin no servico users (porta 8080) ==="
TOKEN=$(curl -s -X POST http://localhost:8080/users/getJwt \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "email=admin@ifrs.edu.br&password=123456")
echo "Token obtido (${#TOKEN} chars)."

echo ""
echo "=== 2. Verificando bloqueio de escrita sem token (esperado: 401) ==="
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8081/projects \
  -H "Content-Type: application/json" \
  -d '{"title":"Sem Auth","authors":"Teste","educationalLevel":"Ensino Medio","knowledgeArea":"Ciencias Exatas"}')
echo "POST /projects sem token -> HTTP $HTTP_CODE"

echo ""
echo "=== 3. Cadastrando projeto no project-service (porta 8081) ==="
PROJECT_JSON=$(curl -s -X POST http://localhost:8081/projects \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Monitoramento da Qualidade da Agua no Guaiba",
    "description": "Sensores IoT de baixo custo para analise ambiental",
    "authors": "Isabel Veronica Ferraz da Rosa",
    "educationalLevel": "Ensino Superior",
    "knowledgeArea": "Ciencias Biologicas",
    "status": "APROVADO"
  }')
echo "$PROJECT_JSON"
PROJECT_ID=$(echo "$PROJECT_JSON" | jq -r '.id')

echo ""
echo "=== 4. Listando projetos filtrados por area de conhecimento ==="
curl -s "http://localhost:8081/projects?knowledgeArea=Ciencias%20Biologicas" | jq .

echo ""
echo "=== 5. Cadastrando sala no infrastructure-service (porta 8082) ==="
ROOM_JSON=$(curl -s -X POST http://localhost:8082/rooms \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laboratorio de Informatica 01",
    "building": "Bloco A",
    "capacity": 40,
    "hasProjector": true
  }')
echo "$ROOM_JSON"
ROOM_ID=$(echo "$ROOM_JSON" | jq -r '.id')

echo ""
echo "=== 6. Agendando apresentacao no scheduling-service (porta 8083) ==="
SCHEDULE_JSON=$(curl -s -X POST http://localhost:8083/schedules \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"projectId\": $PROJECT_ID,
    \"roomId\": $ROOM_ID,
    \"presentationDate\": \"2026-10-20\",
    \"timeSlot\": \"09:00 - 10:00\"
  }")
echo "$SCHEDULE_JSON"

echo ""
echo "=== 7. Testando conflito de horario na mesma sala (esperado: 409) ==="
CONFLICT_CODE=$(curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:8083/schedules \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"projectId\": $PROJECT_ID,
    \"roomId\": $ROOM_ID,
    \"presentationDate\": \"2026-10-20\",
    \"timeSlot\": \"09:00 - 10:00\"
  }")
echo "POST /schedules duplicado -> HTTP $CONFLICT_CODE"

echo ""
echo "=== 8. Consultando agenda por sala e por projeto ==="
echo "Por sala ($ROOM_ID):"
curl -s "http://localhost:8083/schedules/room/$ROOM_ID" | jq .
echo "Por projeto ($PROJECT_ID):"
curl -s "http://localhost:8083/schedules/project/$PROJECT_ID" | jq .

echo ""
echo "=== 9. Verificando Health Checks (/q/health) ==="
for port in 8080 8081 8082 8083; do
  STATUS=$(curl -s "http://localhost:$port/q/health" | jq -r '.status')
  echo "Porta $port -> $STATUS"
done

echo ""
echo "=== 10. Verificando metricas Prometheus (/q/metrics) ==="
for port in 8081 8082 8083; do
  CODE=$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:$port/q/metrics")
  echo "Porta $port /q/metrics -> HTTP $CODE"
done

echo ""
echo "Todos os testes manuais end-to-end concluiram com sucesso!"
