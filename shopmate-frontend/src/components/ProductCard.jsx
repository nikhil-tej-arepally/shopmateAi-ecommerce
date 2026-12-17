import { Link } from "react-router-dom";
import { ShoppingCart, Star } from "lucide-react";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";

export default function ProductCard({ product }) {
  const { addItem } = useCart();
  const { user } = useAuth();
  const id = product.id ?? product.productId;
  const name = product.name || product.title || "Product";
  const price = product.discountPrice ?? product.price ?? 0;
  const image = product.imageUrl || product.image || "https://placehold.co/600x450/f3f4f6/64748b?text=ShopMate";
  return <article className="product-card">
    <Link to={`/products/${id}`} className="product-image"><img src={image} alt={name} onError={(e) => { e.currentTarget.src = "https://placehold.co/600x450/f3f4f6/64748b?text=ShopMate"; }}/>{product.discountPrice && product.price > product.discountPrice && <span className="discount-tag">SALE</span>}</Link>
    <div className="product-info">
      <span className="product-category">{product.category?.name || product.category || product.brand || "Featured"}</span>
      <Link to={`/products/${id}`} className="product-name">{name}</Link>
      <div className="product-meta"><strong>₹{Number(price).toLocaleString("en-IN")}</strong>{product.rating != null && <span><Star size={14} fill="currentColor"/> {product.rating}</span>}</div>
      <button className="add-btn" onClick={async () => { if (!user) { window.location.href = "/login"; return; } try { await addItem(id); alert("Added to cart"); } catch { alert("Could not add item. Please try again."); } }}><ShoppingCart size={16}/> Add to cart</button>
    </div>
  </article>;
}