# 🔍 Smart Product Search System

A comprehensive, scalable product search system for quick-commerce websites built with **Java Spring Boot**, **Elasticsearch**, and **Redis**. This system provides intelligent search capabilities with the same level of sophistication as major e-commerce platforms like Flipkart and Amazon.

## ✨ Features

### 🚀 Core Search Capabilities
- **Instant Search Response**: Real-time autocomplete with typo correction
- **Hybrid Search**: Combines lexical and semantic search for better relevance
- **Smart Ranking**: Multi-factor ranking algorithm considering popularity, ratings, and user behavior
- **Contextual Understanding**: Handles multi-word queries, synonyms, and intent-based searches
- **Spell Correction**: Automatic typo detection and "Did you mean?" suggestions

### 🎯 User Experience
- **Autocomplete with Categories**: Shows products, brands, categories, and popular searches
- **Dynamic Filters**: Category-specific filters (RAM for laptops, flavor for snacks)
- **Multiple Sorting Options**: Price, relevance, ratings, delivery time, offers
- **Search History**: Personal and trending search suggestions
- **Voice & Image Search Ready**: Architecture supports future voice/image search integration

### 🧠 AI-Powered Intelligence
- **Personalization**: Adapts results based on user preferences and behavior
- **Query Rewriting**: Automatically improves vague or partial queries
- **Context Retention**: Understands follow-up queries in conversation
- **Recommendation Engine**: Similar products, frequently bought together, personalized suggestions
- **Behavioral Analytics**: Tracks and learns from user interactions

### 📊 Analytics & Monitoring
- **Real-time Analytics**: Search performance, user behavior, conversion tracking
- **Admin Dashboard**: Search statistics, failed queries, trending products
- **Performance Monitoring**: Response times, cache hit rates, system health
- **A/B Testing Ready**: Framework for testing different ranking algorithms

## 🏗️ Architecture

### Technology Stack
- **Backend**: Java 21, Spring Boot 3.2.0, Spring Data JPA
- **Search Engine**: Elasticsearch 8.11.0 with hybrid search capabilities
- **Caching**: Redis 7.2 for autocomplete and session management
- **Database**: PostgreSQL 16 (H2 for testing)
- **API Documentation**: OpenAPI 3.0 with Swagger UI
- **Build Tool**: Maven 3.9.9
- **Containerization**: Docker & Docker Compose

### System Components
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Frontend  │    │   Mobile App    │    │   Admin Panel   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │     Load Balancer         │
                    └─────────────┬─────────────┘
                                  │
                    ┌─────────────┴─────────────┐
                    │   Spring Boot App         │
                    │   (Search Service)        │
                    └─────────────┬─────────────┘
                                  │
          ┌───────────────────────┼───────────────────────┐
          │                       │                       │
┌─────────┴─────────┐   ┌─────────┴─────────┐   ┌─────────┴─────────┐
│   Elasticsearch   │   │      Redis        │   │   PostgreSQL      │
│   (Search Index)  │   │   (Cache/Session) │   │  (Primary Data)   │
└───────────────────┘   └───────────────────┘   └───────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Docker & Docker Compose (for full setup)

### Option 1: Quick Demo (Mock Mode)
```bash
# Clone the repository
git clone <repository-url>
cd smart-product-search

# Run with mock services (no external dependencies)
mvn spring-boot:run -Dspring-boot.run.profiles=test

# Access the application
open http://localhost:12000
```

### Option 2: Development Setup
```bash
# Start external services (Elasticsearch, Redis, PostgreSQL)
./scripts/start-dev.sh

# Run the application
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Access the application
open http://localhost:8080
```

### Option 3: Production Setup
```bash
# Start complete production environment
./scripts/start-prod.sh

# Access the application
open http://localhost:8080
```

## 📚 API Documentation

### Interactive API Explorer
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api-docs

### Key Endpoints

#### Search API
```http
POST /api/search
Content-Type: application/json

{
  "query": "iPhone 15",
  "page": 0,
  "size": 20,
  "filters": {
    "category": "smartphones",
    "priceRange": {"min": 500, "max": 1500}
  },
  "sortBy": "relevance"
}
```

#### Autocomplete API
```http
POST /api/search/autocomplete
Content-Type: application/json

{
  "query": "iph",
  "limit": 10
}
```

#### Recommendations API
```http
GET /api/search/recommendations/{userId}?limit=10
```

## 🔧 Configuration

### Application Profiles
- **test**: Mock services, H2 database (for quick testing)
- **dev**: External services via Docker, PostgreSQL
- **docker**: Production configuration for containerized deployment

### Key Configuration Files
- `application.yml`: Base configuration
- `application-test.yml`: Test/mock configuration
- `application-docker.yml`: Production Docker configuration
- `docker-compose.yml`: Full production setup
- `docker-compose.dev.yml`: Development services only

## 🎯 Search Features Demo

### 1. Basic Search
```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"query": "iPhone", "page": 0, "size": 10}'
```

### 2. Autocomplete
```bash
curl -X POST http://localhost:8080/api/search/autocomplete \
  -H "Content-Type: application/json" \
  -d '{"query": "iph", "limit": 5}'
```

### 3. Trending Searches
```bash
curl http://localhost:8080/api/search/trending?limit=10
```

### 4. Personalized Recommendations
```bash
curl http://localhost:8080/api/search/recommendations/1?limit=5
```

### 5. Similar Products
```bash
curl http://localhost:8080/api/search/similar/1?limit=5
```

## 📊 Analytics Dashboard

Access the analytics dashboard at: http://localhost:8080/admin

### Available Metrics
- Search volume and trends
- Top performing queries
- Failed search queries
- User behavior analytics
- Product performance metrics
- System health and performance

## 🔍 Search Algorithm

### Ranking Factors
1. **Text Relevance** (40%): Title, description, keyword matches
2. **Popularity** (25%): Click-through rates, conversion rates
3. **User Behavior** (20%): Personal history, preferences
4. **Product Quality** (10%): Ratings, reviews, availability
5. **Business Rules** (5%): Promotions, inventory priority

### Search Flow
```
User Query → Query Processing → Spell Check → Query Expansion
     ↓
Elasticsearch Search ← Redis Cache Check
     ↓
Results Ranking → Personalization → Response Formatting
     ↓
Cache Results → Return to User
```

## 🚀 Deployment

### Docker Deployment
```bash
# Build and deploy
docker-compose up -d

# Scale the application
docker-compose up -d --scale smart-search-app=3

# Monitor services
docker-compose ps
docker-compose logs -f smart-search-app
```

### Kubernetes Deployment
```bash
# Apply Kubernetes manifests (if available)
kubectl apply -f k8s/

# Check deployment status
kubectl get pods
kubectl get services
```

## 🔧 Development

### Project Structure
```
src/
├── main/java/com/quickcommerce/smartsearch/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST API controllers
│   ├── dto/            # Data Transfer Objects
│   ├── model/          # JPA entities
│   ├── repository/     # Data access layer
│   ├── service/        # Business logic
│   └── util/           # Utility classes
├── main/resources/
│   ├── static/         # Web assets (HTML, CSS, JS)
│   ├── application*.yml # Configuration files
│   └── data.sql        # Sample data
└── test/               # Unit and integration tests
```

### Adding New Features
1. **New Search Filter**: Add to `SearchRequest` DTO and implement in `SearchServiceImpl`
2. **New Ranking Factor**: Modify the ranking algorithm in `SearchServiceImpl.calculateRelevanceScore()`
3. **New Analytics**: Add endpoints in `AnalyticsController` and implement in `AnalyticsService`

### Testing
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=SearchServiceTest

# Run integration tests
mvn test -Dtest=*IntegrationTest
```

## 📈 Performance Optimization

### Elasticsearch Optimization
- **Index Settings**: Optimized for search performance
- **Mapping Configuration**: Proper field types and analyzers
- **Query Optimization**: Efficient query structure and caching

### Redis Caching Strategy
- **Autocomplete Cache**: 30-minute TTL for suggestions
- **Search Results Cache**: 1-hour TTL for popular queries
- **User Session Cache**: Session-based caching for personalization

### Application Performance
- **Connection Pooling**: Optimized database connections
- **Async Processing**: Non-blocking operations where possible
- **Batch Operations**: Bulk indexing and updates

## 🔒 Security

### API Security
- **Input Validation**: All inputs validated and sanitized
- **Rate Limiting**: Prevents abuse of search APIs
- **CORS Configuration**: Proper cross-origin resource sharing

### Data Security
- **SQL Injection Prevention**: Parameterized queries
- **XSS Protection**: Output encoding and validation
- **Sensitive Data**: Proper handling of user data

## 🐛 Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check Java version
java -version

# Check if ports are available
netstat -an | grep :8080

# Check Docker services
docker-compose ps
```

#### Search Not Working
```bash
# Check Elasticsearch health
curl http://localhost:9200/_cluster/health

# Check Redis connection
redis-cli ping

# Check application logs
docker-compose logs smart-search-app
```

#### Performance Issues
```bash
# Monitor system resources
docker stats

# Check Elasticsearch performance
curl http://localhost:9200/_nodes/stats

# Monitor application metrics
curl http://localhost:8080/actuator/metrics
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Guidelines
- Follow Java coding standards
- Write unit tests for new features
- Update documentation for API changes
- Use meaningful commit messages

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **Elasticsearch** for powerful search capabilities
- **Spring Boot** for excellent framework support
- **Redis** for high-performance caching
- **Docker** for containerization support

## 📞 Support

For support and questions:
- 📧 Email: support@smartsearch.com
- 📖 Documentation: [Wiki](https://github.com/your-repo/wiki)
- 🐛 Issues: [GitHub Issues](https://github.com/your-repo/issues)
- 💬 Discussions: [GitHub Discussions](https://github.com/your-repo/discussions)

---

**Built with ❤️ for the future of e-commerce search**