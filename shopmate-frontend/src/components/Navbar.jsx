
import { Link, NavLink, useNavigate } from "react-router-dom";
import {
  ShoppingBag,
  ShoppingCart,
  UserRound,
  LogOut,
  LayoutDashboard
} from "lucide-react";

import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";

export default function Navbar() {
  const { user, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();

  const role = String(user?.role || "")
    .replace("ROLE_", "")
    .toUpperCase();

  const isAdmin = role === "ADMIN";

  return (
    <header className="navbar">
      <div className="nav-inner">
        <Link to="/" className="brand">
          <span className="brand-mark"><ShoppingBag size={20} /></span>
          shopmate<span className="brand-dot">.</span>
        </Link>

        <nav className="nav-links">
          <NavLink to="/">Home</NavLink>
          {!isAdmin && user && <NavLink to="/orders">My orders</NavLink>}
          {isAdmin && (
            <NavLink to="/admin">
              <LayoutDashboard size={15} /> Admin dashboard
            </NavLink>
          )}
        </nav>

        <div className="nav-actions">
          {user ? (
            <>
              <span className="welcome">
                Hi, {user.name || user.fullName || user.email}
              </span>

              <button
                className="icon-btn"
                title="Logout"
                onClick={() => {
                  logout();
                  navigate("/");
                }}
              >
                <LogOut size={18} />
              </button>
            </>
          ) : (
            <Link className="login-link" to="/login">
              <UserRound size={17} /> Sign in
            </Link>
          )}

          {!isAdmin && (
            <Link to="/cart" className="cart-link">
              <ShoppingCart size={19} />
              <span>Cart</span>
              <b>{count}</b>
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
