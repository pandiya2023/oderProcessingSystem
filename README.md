# Order Processing System (Spring Boot)

Simple Maven Spring Boot backend (in-memory) for E-commerce order processing.

Features:
- Create orders (multiple items)
- Retrieve order by ID
- Update order status (PENDING, PROCESSING, SHIPPED, DELIVERED)
- Background job updates PENDING -> PROCESSING every 5 minutes
- List orders (optional filter by status)
- Cancel order only when PENDING

Run:
- `mvn spring-boot:run` or build with `mvn package` then `java -jar target/*.jar`

API:
- `POST /api/orders` body: {"customerId":"c1","items":[{"productId":"p1","quantity":2,"price":10.0}]}
- `GET /api/orders/{id}`
- `GET /api/orders?status=PENDING`
- `PUT /api/orders/{id}/status?status=SHIPPED`
- `POST /api/orders/{id}/cancel`

Sample Request and Responses.
-POST/ http://localhost:8080/api/orders/create
	Request:
		{
    "customerId": "CUST001",
    "items": [
        {
            "productId": "PROD100",
            "quantity": 2,
            "price": 499.99
        },
        {
            "productId": "PROD200",
            "quantity": 1,
            "price": 999.00
        }
    ]
	}
	Response:
	{
    "id": "ORD-20251023103906-3",
    "customerId": "CUST001",
    "items": [
        {
            "productId": "PROD100",
            "quantity": 2,
            "price": 499.99
        },
        {
            "productId": "PROD200",
            "quantity": 1,
            "price": 999.0
        }
    ],
    "status": "PENDING",
    "createdAt": "2025-10-23T05:09:06.524185800Z",
    "updatedAt": null
}

-GET http://localhost:8080/api/orders/ORD-20251023103906-3
Response:
{
    "id": "ORD-20251023103906-3",
    "customerId": "CUST001",
    "items": [
        {
            "productId": "PROD100",
            "quantity": 2,
            "price": 499.99
        },
        {
            "productId": "PROD200",
            "quantity": 1,
            "price": 999.0
        }
    ],
    "status": "PROCESSING",
    "createdAt": "2025-10-23T05:07:43.221385400Z",
    "updatedAt": "2025-10-23T05:08:04.978925300Z"
}
- PUT http://localhost:8080/api/orders/{{orderId}}/status?status=SHIPPED
Response:
{
    "id": "ORD-20251023102818-0",
    "customerId": "CUST001",
    "items": [
        {
            "productId": "PROD100",
            "quantity": 2,
            "price": 499.99
        },
        {
            "productId": "PROD200",
            "quantity": 1,
            "price": 999.0
        }
    ],
    "status": "SHIPPED",
    "createdAt": "2025-10-23T04:58:18.341698700Z",
    "updatedAt": "2025-10-23T05:05:12.039173700Z"
}

-GET http://localhost:8080/api/orders?status=PENDING
Response:
[
    {
        "id": "ORD-20251023103545-1",
        "customerId": "CUST001",
        "items": [
            {
                "productId": "PROD100",
                "quantity": 2,
                "price": 499.99
            },
            {
                "productId": "PROD200",
                "quantity": 1,
                "price": 999.0
            }
        ],
        "status": "PENDING",
        "createdAt": "2025-10-23T05:05:45.064921Z",
        "updatedAt": null
    }
]
-POST http://localhost:8080/api/orders/{{orderId}}/cancel
Response :
Order canceled

