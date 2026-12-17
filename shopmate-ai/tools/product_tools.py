
import os
import json
import httpx

from dotenv import load_dotenv
from langchain.tools import tool

load_dotenv()

BACKEND_URL = os.getenv(
    "SPRING_BOOT_BASE_URL",
    "http://localhost:8080"
)


@tool
def search_products(
    keyword: str = "",
    category: str = "",
    min_price: float = None,
    max_price: float = None,
    brand: str = "",
    min_rating: float = None,
    sort_by: str = "newest"
) -> str:
    """
    Search products available in ShopMate.

    Use this for product recommendations and searches
    involving category, price, brand or rating.
    """

    params = {
        "keyword": keyword or None,
        "category": category or None,
        "minPrice": min_price,
        "maxPrice": max_price,
        "brand": brand or None,
        "minRating": min_rating,
        "sortBy": sort_by,
        "page": 0,
        "size": 10
    }

    params = {
        key: value
        for key, value in params.items()
        if value is not None
    }

    try:
        response = httpx.get(
            f"{BACKEND_URL}/api/products/search",
            params=params,
            timeout=15.0
        )

        response.raise_for_status()

        return json.dumps(
            response.json(),
            ensure_ascii=False
        )

    except httpx.HTTPStatusError as e:
        return (
            f"Product search failed. "
            f"HTTP status: {e.response.status_code}"
        )

    except httpx.RequestError:
        return "Could not connect to the ShopMate backend."


@tool
def get_product_details(product_id: int) -> str:
    """
    Retrieve complete details of a ShopMate product
    using its product ID.
    """

    try:
        response = httpx.get(
            f"{BACKEND_URL}/api/products/{product_id}",
            timeout=15.0
        )

        if response.status_code == 404:
            return "This product was not found in ShopMate."

        response.raise_for_status()

        return json.dumps(
            response.json(),
            ensure_ascii=False
        )

    except httpx.HTTPStatusError as e:
        return (
            f"Product details request failed. "
            f"HTTP status: {e.response.status_code}"
        )

    except httpx.RequestError:
        return "Could not connect to the ShopMate backend."


@tool
def compare_products(product_ids: list[int]) -> str:
    """
    Compare 2 to 4 ShopMate products using their IDs.

    Use this when a customer asks to compare products.
    The product IDs must come from actual ShopMate products.
    """

    if len(product_ids) < 2 or len(product_ids) > 4:
        return "You can compare between 2 and 4 products."

    if any(product_id <= 0 for product_id in product_ids):
        return "Product IDs must be positive numbers."

    if len(set(product_ids)) != len(product_ids):
        return "Please provide different product IDs."

    try:
        response = httpx.post(
            f"{BACKEND_URL}/api/products/compare",
            json={
                "productIds": product_ids
            },
            timeout=15.0
        )

        response.raise_for_status()

        return json.dumps(
            response.json(),
            ensure_ascii=False
        )

    except httpx.HTTPStatusError as e:
        return (
            f"Product comparison failed. "
            f"HTTP status: {e.response.status_code}"
        )

    except httpx.RequestError:
        return "Could not connect to the ShopMate backend."
