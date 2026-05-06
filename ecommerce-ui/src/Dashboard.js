import { useCallback, useEffect, useState } from "react";
import AddProduct from "./AddProduct";

function Dashboard() {
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [cart, setCart] = useState([]);
  const [message, setMessage] = useState("");
  const [stockMap, setStockMap] = useState({});
  const token = localStorage.getItem("token");

  const getAuthHeaders = useCallback(() => ({
    Authorization: "Bearer " + token
  }), [token]);

  const loadProducts = useCallback(async () => {
    const res = await fetch("http://localhost:8080/products", {
      headers: getAuthHeaders()
    });

    const productsData = await res.json();
    setProducts(productsData);

    const stockData = {};

    for (const product of productsData) {
      try {
        const stockRes = await fetch(`http://localhost:8080/inventory/${product.id}`, {
          headers: getAuthHeaders()
        });

        if (stockRes.ok) {
          const data = await stockRes.json();
          stockData[product.id] = data.quantity;
        } else {
          stockData[product.id] = 0;
        }
      } catch (error) {
        stockData[product.id] = 0;
      }
    }

    setStockMap(stockData);
  }, [getAuthHeaders]);

  const loadCart = useCallback(async () => {
    const res = await fetch("http://localhost:8080/cart", {
      headers: getAuthHeaders()
    });

    if (res.ok) {
      setCart(await res.json());
    }
  }, [getAuthHeaders]);

  useEffect(() => {
    loadProducts();
    loadCart();
  }, [loadProducts, loadCart]);

  const addToCart = async () => {
    if (!selectedProduct) {
      setMessage("Please select a product");
      return;
    }

    const res = await fetch("http://localhost:8080/cart", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        ...getAuthHeaders()
      },
      body: JSON.stringify({
        productId: selectedProduct.id,
        quantity
      })
    });

    const data = await res.json();

    if (res.ok) {
      setMessage(`${data.productName} added to cart`);
      await loadCart();
    } else {
      setMessage(data.message || "Could not add item to cart");
    }
  };

  const removeFromCart = async (cartItemId) => {
    const res = await fetch(`http://localhost:8080/cart/${cartItemId}`, {
      method: "DELETE",
      headers: getAuthHeaders()
    });

    if (res.ok) {
      await loadCart();
    }
  };

  const checkout = async () => {
    const res = await fetch("http://localhost:8080/cart/checkout", {
      method: "POST",
      headers: getAuthHeaders()
    });

    const data = await res.json();

    if (res.ok) {
      setMessage(`Order ${data.status}. Total: Rs ${data.totalAmount}`);
      setCart([]);
      await loadProducts();
    } else {
      setMessage(data.message || "Checkout failed");
    }
  };

  const cartTotal = cart.reduce((total, item) => total + item.totalPrice, 0);

  return (
    <div style={{ padding: 20, fontFamily: "Arial" }}>
      <h2>Dashboard</h2>

      <AddProduct onProductAdded={loadProducts} />

      <div style={{ display: "flex", gap: 20, flexWrap: "wrap", marginTop: 20 }}>
        {products.map(product => (
          <div
            key={product.id}
            onClick={() => setSelectedProduct(product)}
            style={{
              border: selectedProduct?.id === product.id ? "2px solid green" : "1px solid gray",
              borderRadius: 8,
              padding: 15,
              width: 200,
              cursor: "pointer",
              boxShadow: "2px 2px 10px rgba(0,0,0,0.1)"
            }}
          >
            <h4>{product.name}</h4>
            <p>Rs {product.price}</p>
            <p>Stock: {stockMap[product.id] ?? "..."}</p>
          </div>
        ))}
      </div>

      <div style={{ marginTop: 20 }}>
        <label>Quantity: </label>
        <input
          type="number"
          value={quantity}
          min="1"
          onChange={(e) => setQuantity(Number(e.target.value))}
        />
      </div>

      <button
        onClick={addToCart}
        style={{
          marginTop: 20,
          padding: "10px 20px",
          backgroundColor: "green",
          color: "white",
          border: "none",
          borderRadius: 5
        }}
      >
        Add to Cart
      </button>

      <div style={{ marginTop: 30 }}>
        <h3>Cart</h3>

        {cart.length === 0 ? (
          <p>No items in cart</p>
        ) : (
          <div>
            {cart.map(item => (
              <div
                key={item.id}
                style={{
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "center",
                  borderBottom: "1px solid #ddd",
                  padding: "10px 0",
                  maxWidth: 520
                }}
              >
                <span>{item.productName} x {item.quantity}</span>
                <span>Rs {item.totalPrice}</span>
                <button onClick={() => removeFromCart(item.id)}>Remove</button>
              </div>
            ))}

            <p>Total: Rs {cartTotal}</p>
            <button onClick={checkout}>Checkout</button>
          </div>
        )}
      </div>

      <p style={{ marginTop: 20 }}>{message}</p>
    </div>
  );
}

export default Dashboard;
