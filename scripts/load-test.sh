#!/bin/bash

# Script to quickly test all API endpoints and generate telemetry data

API_BASE="http://localhost:8080/api"
ITERATIONS=20

echo "🚀 Starting API load test..."

for i in $(seq 1 $ITERATIONS); do
    echo "📊 Iteration $i/$ITERATIONS"

    # Hello endpoint
    curl -s "$API_BASE/hello?name=User$i" > /dev/null
    echo "  ✅ Hello request sent"

    # Slow endpoint
    curl -s "$API_BASE/slow" > /dev/null &
    echo "  ⏱️  Slow request sent (async)"

    # Error endpoint (50% chance of error)
    curl -s "$API_BASE/error" > /dev/null
    echo "  ⚠️  Error request sent"

    # Small delay between iterations
    sleep 0.5
done

# Wait for background processes
wait

echo "✨ Load test completed!"
echo "📈 Check Grafana at http://localhost:3000"
echo "   - View traces in Tempo"
echo "   - View logs in Loki"
echo "   - View metrics in Mimir"

