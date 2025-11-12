#!/bin/bash

# Stop production environment script
echo "🛑 Stopping Smart Product Search Production Environment..."

# Stop and remove containers
docker-compose down

echo "✅ Production environment stopped!"
echo ""
echo "💡 To remove all data volumes (WARNING: This will delete all data):"
echo "  docker-compose down -v"
echo ""
echo "🧹 To clean up unused Docker resources:"
echo "  docker system prune -f"