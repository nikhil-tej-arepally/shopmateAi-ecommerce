import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { fetchCart, addCartItem } from "../api/cart";
import { useAuth } from "./AuthContext";

const CartContext = createContext(null);
function normalizeItems(data) {
  if (Array.isArray(data)) return data;
  return data?.items || data?.cartItems || data?.content || [];
}
export function CartProvider({ children }) {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const refreshCart = async () => {
    if (!localStorage.getItem("shopmate_token")) { setItems([]); return; }
    setLoading(true);
    try { setItems(normalizeItems(await fetchCart())); }
    catch { setItems([]); }
    finally { setLoading(false); }
  };
  useEffect(() => { refreshCart(); }, [user]);
  const addItem = async (productId, quantity = 1) => {
    await addCartItem(productId, quantity);
    await refreshCart();
  };
  const count = items.reduce((sum, item) => sum + Number(item.quantity || 0), 0);
  const value = useMemo(() => ({ items, count, loading, refreshCart, addItem }), [items, count, loading]);
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}
export const useCart = () => useContext(CartContext);