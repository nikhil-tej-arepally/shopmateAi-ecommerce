
import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Trash2, Minus, Plus, ShoppingBag } from "lucide-react";

import { deleteCartItem, updateCartItem } from "../api/cart";
import { createOrder } from "../api/orders";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";

export default function Cart() {
  const { items, refreshCart, loading } = useCart();
  const { user } = useAuth();
  const navigate = useNavigate();

  const [busy, setBusy] = useState(false);
  const [shippingAddress, setShippingAddress] = useState("");

  useEffect(() => {
    refreshCart();
  }, []);

  const itemId = (item) => item.cartItemId ?? item.id;

  // Backend CartItemResponse returns unitPrice and lineTotal.
  const subtotal = items.reduce(
    (sum, item) => sum + Number(item.lineTotal ?? 0),
    0
  );

  const change = async (item, quantity) => {
    try {
      if (quantity < 1) {
        await deleteCartItem(itemId(item));
      } else {
        await updateCartItem(itemId(item), quantity);
      }

      await refreshCart();
    } catch (error) {
      console.error("Cart update error:", error.response?.data || error);
      alert("Could not update cart.");
    }
  };

  const checkout = async () => {
    if (!user) {
      navigate("/login");
      return;
    }

    if (!items.length) {
      alert("Your cart is empty.");
      return;
    }

    if (!shippingAddress.trim()) {
      alert("Please enter your shipping address.");
      return;
    }

    if (!window.confirm("Are you sure you want to place this order?")) {
      return;
    }

    setBusy(true);

    try {
      const order = await createOrder(shippingAddress.trim());

      await refreshCart();

      alert(
        `Order placed successfully${order?.id ? `! Order ID: ${order.id}` : "!"}`
      );

      navigate("/orders");
    } catch (error) {
      console.error(
        "Checkout error:",
        error.response?.data || error
      );

      const message =
        error.response?.data?.message ||
        error.response?.data?.error ||
        "Order could not be placed. Please try again.";

      alert(message);
    } finally {
      setBusy(false);
    }
  };

  if (!user) {
    return (
      <div className="empty-state cart-empty">
        <ShoppingBag size={38} />
        <h2>Sign in to view your cart</h2>
        <Link className="primary-btn" to="/login">
          Sign in
        </Link>
      </div>
    );
  }

  return (
    <section className="cart-page">

      <div className="section-heading">
        <div>
          <span className="eyebrow">YOUR SELECTION</span>
          <h2>Your cart</h2>
        </div>

        <Link to="/" className="back-link">
          Continue shopping
        </Link>
      </div>

      {loading ? (
        <p>Loading cart...</p>
      ) : !items.length ? (

        <div className="empty-state">
          <ShoppingBag size={38} />
          <h3>Your cart is empty</h3>
          <p>Looks like you haven't added anything yet.</p>

          <Link className="primary-btn" to="/">
            Explore products
          </Link>
        </div>

      ) : (

        <div className="cart-layout">

          <div className="cart-items">

            {items.map((item) => (

              <article
                className="cart-item"
                key={itemId(item)}
              >

                <img
                  src={
                    item.imageUrl ||
                    "https://placehold.co/120x120?text=Item"
                  }
                  alt={item.name || "Product"}
                />

                <div className="cart-item-info">

                  <b>{item.name || "Product"}</b>

                  <span>
                    ₹{Number(item.unitPrice ?? 0).toLocaleString("en-IN")}
                  </span>

                  <div className="quantity">

                    <button
                      onClick={() =>
                        change(item, Number(item.quantity) - 1)
                      }
                    >
                      <Minus size={13} />
                    </button>

                    <span>{item.quantity}</span>

                    <button
                      onClick={() =>
                        change(item, Number(item.quantity) + 1)
                      }
                    >
                      <Plus size={13} />
                    </button>

                  </div>

                </div>

                <button
                  className="remove-btn"
                  onClick={() => change(item, 0)}
                  aria-label="Remove item"
                >
                  <Trash2 size={17} />
                </button>

              </article>

            ))}

          </div>

          <aside className="summary-card">

            <h3>Order summary</h3>

            <div>
              <span>Subtotal</span>
              <b>
                ₹{subtotal.toLocaleString("en-IN")}
              </b>
            </div>

            <label htmlFor="shippingAddress">
              Shipping address
            </label>

            <textarea
              id="shippingAddress"
              value={shippingAddress}
              onChange={(event) =>
                setShippingAddress(event.target.value)
              }
              placeholder="Enter your complete delivery address"
              rows={4}
            />

            <div>
              <span>Shipping</span>
              <b>Calculated at checkout</b>
            </div>

            <div className="summary-total">
              <span>Estimated total</span>
              <strong>
                ₹{subtotal.toLocaleString("en-IN")}
              </strong>
            </div>

            <button
              className="primary-btn full-btn"
              disabled={busy || loading}
              onClick={checkout}
            >
              {busy ? "Placing order..." : "Place order"}
            </button>

            <small>
              Final price and stock are validated by the server.
            </small>

          </aside>

        </div>

      )}

    </section>
  );
}
