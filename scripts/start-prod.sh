#!/bin/bash

# Start production environment script
echo "🚀 Starting Smart Product Search Production Environment..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Build and start all services
echo "🏗️  Building application..."
docker-compose build

echo "📦 Starting all services..."
docker-compose up -d

# Wait for services to be healthy
echo "⏳ Waiting for services to be ready..."
sleep 60

# Check service health
echo "🔍 Checking service health..."
docker-compose ps

# Show connection information
echo ""
echo "✅ Production environment is ready!"
echo ""
echo "📋 Service Information:"
echo "  🌐 Application: http://localhost:8080"
echo "  📚 API Documentation: http://localhost:8080/swagger-ui.html"
echo "  🔍 Elasticsearch: http://localhost:9200"
echo "  🗄️  Redis: localhost:6379"
echo "  🐘 PostgreSQL: localhost:5432"
echo ""
echo "🔧 Optional monitoring services:"
echo "  docker-compose --profile monitoring up -d"
echo "  📊 Kibana: http://localhost:5601"
echo "  🔍 Redis Insight: http://localhost:8001"
echo ""
echo "🛑 To stop services:"
echo "  ./scripts/stop-prod.sh"