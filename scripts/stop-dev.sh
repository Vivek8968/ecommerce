#!/bin/bash

# Stop development environment script
echo "🛑 Stopping Smart Product Search Development Environment..."

# Stop and remove containers
docker-compose -f docker-compose.dev.yml down

echo "✅ Development environment stopped!"
echo ""
echo "💡 To remove all data volumes (WARNING: This will delete all data):"
echo "  docker-compose -f docker-compose.dev.yml down -v"