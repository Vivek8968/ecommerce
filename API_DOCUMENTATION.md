# 📚 Smart Product Search API Documentation

This document provides comprehensive documentation for the Smart Product Search System APIs.

## 🌐 Base URL

- **Development**: `http://localhost:8080`
- **Production**: `https://your-domain.com`

## 🔐 Authentication

Currently, the API is open for development. In production, you would typically implement:
- API Key authentication
- JWT tokens
- OAuth 2.0

## 📋 API Overview

The system provides three main API groups:

1. **Search API** - Core search functionality
2. **Analytics API** - Search analytics and reporting
3. **Admin API** - Administrative functions

## 🔍 Search API

### 1. Product Search

**Endpoint**: `POST /api/search`

**Description**: Perform intelligent product search with filters and personalization.

**Request Body**:
```json
{
  "query": "iPhone 15",
  "page": 0,
  "size": 20,
  "filters": {
    "category": "smartphones",
    "brand": "Apple",
    "priceRange": {
      "min": 500,
      "max": 1500
    },
    "rating": {
      "min": 4.0
    },
    "availability": true,
    "deliveryTime": 60
  },
  "sortBy": "relevance",
  "userId": 123
}
```

**Response**:
```json
{
  "products": [
    {
      "id": 1,
      "name": "iPhone 15 Pro",
      "description": "Latest iPhone with advanced features",
      "sku": "IPH15PRO256",
      "category": {
        "id": 1,
        "name": "Smartphones",
        "slug": "smartphones"
      },
      "brand": {
        "id": 1,
        "name": "Apple",
        "slug": "apple"
      },
      "price": 999.99,
      "discountedPrice": 899.99,
      "discountPercentage": 10.0,
      "stockQuantity": 50,
      "available": true,
      "rating": 4.5,
      "reviewCount": 1250,
      "imageUrls": [
        "https://example.com/iphone15pro-1.jpg",
        "https://example.com/iphone15pro-2.jpg"
      ],
      "tags": ["smartphone", "5G", "premium"],
      "attributes": {
        "storage": "256GB",
        "color": "Natural Titanium",
        "screen_size": "6.1 inch"
      },
      "deliveryTimeMinutes": 30,
      "deliveryText": "Delivery in 30 mins",
      "featured": true,
      "trending": true,
      "relevanceScore": 0.95
    }
  ],
  "metadata": {
    "totalResults": 150,
    "currentPage": 0,
    "pageSize": 20,
    "totalPages": 8,
    "responseTimeMs": 45,
    "searchId": "search_123456789"
  },
  "availableFilters": [
    {
      "name": "brand",
      "displayName": "Brand",
      "type": "multi_select",
      "options": [
        {
          "value": "apple",
          "displayName": "Apple",
          "count": 25
        },
        {
          "value": "samsung",
          "displayName": "Samsung",
          "count": 30
        }
      ]
    }
  ],
  "suggestions": [
    {
      "text": "iPhone 15 Pro Max",
      "type": "PRODUCT",
      "score": 0.9
    }
  ],
  "correctedQuery": null,
  "hasMore": true
}
```

### 2. Autocomplete

**Endpoint**: `POST /api/search/autocomplete`

**Description**: Get real-time autocomplete suggestions with typo correction.

**Request Body**:
```json
{
  "query": "iph",
  "limit": 10,
  "userId": 123
}
```

**Response**:
```json
{
  "suggestions": [
    {
      "text": "iPhone 15",
      "highlightedText": "<em>iph</em>one 15",
      "type": "PRODUCT",
      "entityId": 1,
      "imageUrl": "https://example.com/iphone15-thumb.jpg",
      "score": 1.0,
      "trending": true
    },
    {
      "text": "iPhone 14",
      "highlightedText": "<em>iph</em>one 14",
      "type": "PRODUCT",
      "entityId": 2,
      "imageUrl": "https://example.com/iphone14-thumb.jpg",
      "score": 0.9,
      "trending": false
    },
    {
      "text": "Apple",
      "highlightedText": "Apple",
      "type": "BRAND",
      "entityId": 1,
      "imageUrl": "https://example.com/apple-logo.jpg",
      "score": 0.8,
      "trending": false
    }
  ],
  "correctedQuery": "iPhone",
  "responseTimeMs": 15
}
```

### 3. Trending Searches

**Endpoint**: `GET /api/search/trending`

**Parameters**:
- `limit` (optional): Number of trending searches to return (default: 10)

**Response**:
```json
[
  {
    "text": "iPhone 15",
    "type": "PRODUCT",
    "score": 1.0,
    "trending": true
  },
  {
    "text": "Samsung Galaxy S24",
    "type": "PRODUCT",
    "score": 0.9,
    "trending": true
  }
]
```

### 4. Personalized Recommendations

**Endpoint**: `GET /api/search/recommendations/{userId}`

**Parameters**:
- `userId`: User ID for personalized recommendations
- `limit` (optional): Number of recommendations (default: 10)

**Response**:
```json
[
  {
    "id": 1,
    "name": "iPhone 15 Pro",
    "price": 999.99,
    "discountedPrice": 899.99,
    "rating": 4.5,
    "imageUrls": ["https://example.com/iphone15pro.jpg"],
    "relevanceScore": 0.95
  }
]
```

### 5. Similar Products

**Endpoint**: `GET /api/search/similar/{productId}`

**Parameters**:
- `productId`: Product ID to find similar products for
- `limit` (optional): Number of similar products (default: 10)

### 6. Frequently Bought Together

**Endpoint**: `GET /api/search/frequently-bought-together/{productId}`

**Parameters**:
- `productId`: Product ID to find frequently bought together items
- `limit` (optional): Number of products (default: 5)

### 7. Search History

**Endpoint**: `GET /api/search/history/{userId}`

**Parameters**:
- `userId`: User ID to get search history for
- `limit` (optional): Number of history items (default: 20)

**Response**:
```json
[
  "iPhone 15",
  "Samsung Galaxy S24",
  "MacBook Pro",
  "AirPods Pro"
]
```

### 8. Spell Check

**Endpoint**: `GET /api/search/spell-check`

**Parameters**:
- `query`: Query to check spelling for

**Response**:
```json
{
  "originalQuery": "iphon",
  "correctedQuery": "iPhone",
  "suggestions": ["iPhone", "phone"]
}
```

### 9. Track User Behavior

**Endpoint**: `POST /api/search/track`

**Description**: Track user interactions for analytics and personalization.

**Request Body**:
```json
{
  "userId": 123,
  "productId": 1,
  "behaviorType": "CLICK",
  "searchQuery": "iPhone 15",
  "sessionId": "session_123456"
}
```

**Behavior Types**:
- `SEARCH`: User performed a search
- `CLICK`: User clicked on a product
- `VIEW`: User viewed product details
- `ADD_TO_CART`: User added product to cart
- `PURCHASE`: User purchased the product

## 📊 Analytics API

### 1. Dashboard Data

**Endpoint**: `GET /api/analytics/dashboard`

**Response**:
```json
{
  "totalSearches": 150000,
  "totalUsers": 5000,
  "averageResponseTime": 45,
  "topQueries": [
    {
      "query": "iPhone",
      "count": 1500,
      "conversionRate": 0.15
    }
  ],
  "searchTrends": [
    {
      "date": "2024-01-01",
      "searches": 1200
    }
  ],
  "categoryDistribution": [
    {
      "category": "Smartphones",
      "percentage": 35.5
    }
  ]
}
```

### 2. Search Statistics

**Endpoint**: `GET /api/analytics/search-stats`

**Parameters**:
- `startDate` (optional): Start date for statistics
- `endDate` (optional): End date for statistics

### 3. Top Queries

**Endpoint**: `GET /api/analytics/top-queries`

**Parameters**:
- `limit` (optional): Number of top queries (default: 50)
- `timeRange` (optional): Time range (day, week, month)

### 4. Failed Queries

**Endpoint**: `GET /api/analytics/failed-queries`

**Description**: Get queries that returned no results.

### 5. User Behavior Analytics

**Endpoint**: `GET /api/analytics/user-behavior/{userId}`

**Parameters**:
- `userId`: User ID for behavior analytics

## 🔧 Admin API

### 1. Refresh Search Index

**Endpoint**: `POST /api/admin/index/refresh`

**Description**: Refresh the Elasticsearch index.

### 2. Index Product

**Endpoint**: `POST /api/admin/index/product/{productId}`

**Description**: Index a specific product in Elasticsearch.

### 3. Remove Product from Index

**Endpoint**: `DELETE /api/admin/index/product/{productId}`

**Description**: Remove a product from the search index.

### 4. Bulk Index Products

**Endpoint**: `POST /api/admin/index/bulk`

**Description**: Bulk index multiple products.

**Request Body**:
```json
{
  "productIds": [1, 2, 3, 4, 5]
}
```

### 5. Index All Products

**Endpoint**: `POST /api/admin/index/all`

**Description**: Re-index all products from the database.

### 6. Product Statistics

**Endpoint**: `GET /api/admin/stats/products`

**Response**:
```json
{
  "totalProducts": 10000,
  "indexedProducts": 9950,
  "availableProducts": 8500,
  "outOfStockProducts": 1500,
  "averageRating": 4.2,
  "topCategories": [
    {
      "name": "Smartphones",
      "count": 2500
    }
  ]
}
```

## 🚨 Error Handling

### Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid search query",
  "path": "/api/search",
  "details": {
    "field": "query",
    "rejectedValue": "",
    "message": "Query cannot be empty"
  }
}
```

### Common HTTP Status Codes

- `200 OK`: Successful request
- `400 Bad Request`: Invalid request parameters
- `404 Not Found`: Resource not found
- `429 Too Many Requests`: Rate limit exceeded
- `500 Internal Server Error`: Server error

## 📈 Rate Limiting

The API implements rate limiting to prevent abuse:

- **Search API**: 100 requests per minute per IP
- **Autocomplete API**: 200 requests per minute per IP
- **Analytics API**: 50 requests per minute per IP
- **Admin API**: 20 requests per minute per IP

Rate limit headers are included in responses:
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1642248600
```

## 🔍 Search Query Syntax

### Basic Search
```
iPhone 15
```

### Phrase Search
```
"iPhone 15 Pro"
```

### Boolean Operators
```
iPhone AND (Pro OR Max)
iPhone NOT Mini
```

### Wildcard Search
```
iPh*
*phone
```

### Field-Specific Search
```
name:iPhone
brand:Apple
category:smartphones
```

### Range Queries
```
price:[500 TO 1000]
rating:[4 TO 5]
```

## 📝 Request/Response Examples

### Complex Search Request

```bash
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "smartphone under 1000",
    "page": 0,
    "size": 20,
    "filters": {
      "category": "smartphones",
      "priceRange": {
        "min": 0,
        "max": 1000
      },
      "rating": {
        "min": 4.0
      },
      "availability": true
    },
    "sortBy": "price_asc",
    "userId": 123
  }'
```

### Autocomplete Request

```bash
curl -X POST http://localhost:8080/api/search/autocomplete \
  -H "Content-Type: application/json" \
  -d '{
    "query": "samsu",
    "limit": 5,
    "userId": 123
  }'
```

### Track User Behavior

```bash
curl -X POST http://localhost:8080/api/search/track \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 123,
    "productId": 1,
    "behaviorType": "CLICK",
    "searchQuery": "iPhone 15",
    "sessionId": "session_123456"
  }'
```

## 🧪 Testing the API

### Using cURL

```bash
# Basic search
curl -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"query": "iPhone", "page": 0, "size": 10}'

# Get trending searches
curl http://localhost:8080/api/search/trending?limit=5

# Get recommendations
curl http://localhost:8080/api/search/recommendations/1?limit=5
```

### Using Postman

1. Import the OpenAPI specification from `/api-docs`
2. Set the base URL to `http://localhost:8080`
3. Use the pre-configured requests

### Using Swagger UI

Visit `http://localhost:8080/swagger-ui.html` for interactive API testing.

## 📚 SDK and Client Libraries

### JavaScript/TypeScript

```javascript
const searchClient = new SmartSearchClient({
  baseUrl: 'http://localhost:8080',
  apiKey: 'your-api-key'
});

// Search products
const results = await searchClient.search({
  query: 'iPhone 15',
  page: 0,
  size: 20
});

// Get autocomplete suggestions
const suggestions = await searchClient.autocomplete({
  query: 'iph',
  limit: 10
});
```

### Python

```python
from smart_search_client import SmartSearchClient

client = SmartSearchClient(
    base_url='http://localhost:8080',
    api_key='your-api-key'
)

# Search products
results = client.search(
    query='iPhone 15',
    page=0,
    size=20
)

# Get autocomplete suggestions
suggestions = client.autocomplete(
    query='iph',
    limit=10
)
```

## 🔧 Configuration

### Environment Variables

```bash
# Application
SPRING_PROFILES_ACTIVE=production
SERVER_PORT=8080

# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/smartsearch
SPRING_DATASOURCE_USERNAME=smartsearch
SPRING_DATASOURCE_PASSWORD=your-password

# Elasticsearch
SPRING_DATA_ELASTICSEARCH_URIS=http://localhost:9200

# Redis
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379

# API Configuration
API_RATE_LIMIT_ENABLED=true
API_RATE_LIMIT_REQUESTS_PER_MINUTE=100
```

## 📊 Monitoring and Metrics

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Metrics

```bash
curl http://localhost:8080/actuator/metrics
```

### Prometheus Metrics

```bash
curl http://localhost:8080/actuator/prometheus
```

## 🔒 Security Best Practices

1. **Use HTTPS** in production
2. **Implement API authentication** (API keys, JWT)
3. **Validate all inputs** to prevent injection attacks
4. **Implement rate limiting** to prevent abuse
5. **Log security events** for monitoring
6. **Use CORS** properly for web applications
7. **Sanitize search queries** to prevent XSS

## 📞 Support

For API support:
- 📧 Email: api-support@smartsearch.com
- 📖 Documentation: [API Wiki](https://github.com/your-repo/wiki/API)
- 🐛 Issues: [GitHub Issues](https://github.com/your-repo/issues)
- 💬 Community: [Discord](https://discord.gg/smartsearch)

---

**Happy Searching! 🔍**