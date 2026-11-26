#!/bin/bash

echo "Verifying Tempo and observability stack setup..."
echo "============================================="
echo ""

# Function to check if service is healthy
check_service() {
    local service_name=$1
    local port=$2
    local endpoint=$3

    echo -n "Checking $service_name on port $port... "
    if curl -s -f "http://localhost:$port$endpoint" > /dev/null 2>&1; then
        echo "✓ OK"
        return 0
    else
        echo "✗ FAILED"
        return 1
    fi
}

# Check all services
echo "1. Checking service health:"
echo "----------------------------"
check_service "Grafana" 3000 "/api/health"
check_service "Loki" 3100 "/ready"
check_service "Tempo" 3200 "/ready"
check_service "Prometheus" 9090 "/-/healthy"
check_service "Promtail" 9080 "/ready"

echo ""
echo "2. Checking Tempo trace ingestion:"
echo "-----------------------------------"
# Send a test trace to Tempo
curl -X POST http://localhost:4317/v1/traces \
  -H "Content-Type: application/json" \
  -d '{
    "resourceSpans": [{
      "resource": {
        "attributes": [{
          "key": "service.name",
          "value": {"stringValue": "test-service"}
        }]
      },
      "scopeSpans": [{
        "spans": [{
          "traceId": "5b8efff798038103d269b633813fc60c",
          "spanId": "eee19b7ec3c1b174",
          "name": "test-span",
          "startTimeUnixNano": "'$(date +%s%N)'",
          "endTimeUnixNano": "'$(date +%s%N)'"
        }]
      }]
    }]
  }' 2>/dev/null

if [ $? -eq 0 ]; then
    echo "✓ Test trace sent successfully"
else
    echo "✗ Failed to send test trace"
fi

echo ""
echo "3. Checking Grafana datasources:"
echo "---------------------------------"
# Check if datasources are configured in Grafana
datasources=$(curl -s http://admin:admin@localhost:3000/api/datasources 2>/dev/null)

if echo "$datasources" | grep -q "Loki"; then
    echo "✓ Loki datasource configured"
else
    echo "✗ Loki datasource not found"
fi

if echo "$datasources" | grep -q "Tempo"; then
    echo "✓ Tempo datasource configured"
else
    echo "✗ Tempo datasource not found"
fi

if echo "$datasources" | grep -q "Prometheus"; then
    echo "✓ Prometheus datasource configured"
else
    echo "✗ Prometheus datasource not found"
fi

echo ""
echo "4. Checking log collection:"
echo "---------------------------"
# Check if Promtail is collecting logs
if [ -f "logs/application.log" ]; then
    echo "✓ Application log file exists"

    # Check if logs are being pushed to Loki
    logs_count=$(curl -s "http://localhost:3100/loki/api/v1/query_range?query={job=\"quarkus\"}&limit=1" 2>/dev/null | grep -c "stream")
    if [ "$logs_count" -gt 0 ]; then
        echo "✓ Logs are being collected by Loki"
    else
        echo "✗ No logs found in Loki"
    fi
else
    echo "✗ Application log file not found"
fi

echo ""
echo "5. Testing trace-to-logs correlation:"
echo "--------------------------------------"
# Query Tempo for the test trace
trace_query=$(curl -s "http://localhost:3200/api/traces/5b8efff798038103d269b633813fc60c" 2>/dev/null)
if [ ! -z "$trace_query" ] && [ "$trace_query" != "trace not found" ]; then
    echo "✓ Test trace found in Tempo"
    echo "  Trace ID: 5b8efff798038103d269b633813fc60c"
else
    echo "✗ Test trace not found in Tempo (this is normal if Tempo just started)"
fi

echo ""
echo "============================================="
echo "Verification complete!"
echo ""
echo "Next steps:"
echo "1. Restart all services: docker-compose down && docker-compose up -d"
echo "2. Run your Quarkus application to generate traces"
echo "3. Access Grafana at http://localhost:3000 (admin/admin)"
echo "4. Use the Explore tab to view correlated traces and logs"