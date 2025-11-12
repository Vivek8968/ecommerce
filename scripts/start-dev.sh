#!/bin/bash

# Start development environment script
echo "🚀 Starting Smart Product Search Development Environment..."

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker first."
    exit 1
fi

# Start external services
echo "📦 Starting external services (Elasticsearch, Redis, PostgreSQL)..."
docker-compose -f docker-compose.dev.yml up -d

# Wait for services to be healthy
echo "⏳ Waiting for services to be ready..."
sleep 30

# Check service health
echo "🔍 Checking service health..."
docker-compose -f docker-compose.dev.yml ps

# Show connection information
echo ""
echo "✅ Development environment is ready!"
echo ""
echo "📋 Service Information:"
echo "  🔍 Elasticsearch: http://localhost:9200"
echo "  🗄️  Redis: localhost:6379"
echo "  🐘 PostgreSQL: localhost:5432"
echo "     - Database: smartsearch"
echo "     - Username: smartsearch"
echo "     - Password: smartsearch123"
echo ""
echo "🏃 To start the application:"
echo "  mvn spring-boot:run -Dspring-boot.run.profiles=dev"
echo ""
echo "🛑 To stop services:"
echo "  ./scripts/stop-dev.sh"