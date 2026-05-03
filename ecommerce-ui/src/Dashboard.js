import { useEffect, useState } from "react";

function Dashboard() {
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("token");

  // 🔥 Load products only (no customers needed)
  useEffect(() => {
    fetch("http://localhost:8080/products", {
      headers: { Authorization: "Bearer " + token }
    })
      .then(res => res.json())
      .then(setProducts);
  }, []);

  // 🔥 Place order (NO customerId now)
  const placeOrder = async () => {
    if (!selectedProduct) {
      setMessage("Please select a product");
      return;
    }

    const res = await fetch("http://localhost:8080/orders", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        items: [
          {
            productId: selectedProduct.id,
            quantity: quantity
          }
        ]
      })
    });

    const data = await res.json();

    if (res.ok) {
      setMessage("✅ Order placed! ₹" + data.totalAmount);
    } else {
      setMessage("❌ " + data.message);
    }
  };

  return (
    <div style={{ padding: 20, fontFamily: "Arial" }}>
      <h2>🛒 Dashboard</h2>

      {/* 🔥 Product Cards */}
      <div style={{ display: "flex", gap: 20, flexWrap: "wrap" }}>
        {products.map(p => (
          <div
            key={p.id}
            onClick={() => setSelectedProduct(p)}
            style={{
              border: selectedProduct?.id === p.id ? "2px solid green" : "1px solid gray",
              borderRadius: 10,
              padding: 15,
              width: 200,
              cursor: "pointer",
              boxShadow: "2px 2px 10px rgba(0,0,0,0.1)"
            }}
          >
            <h4>{p.name}</h4>
            <p>₹{p.price}</p>
            <p>Stock: {p.stock}</p>
          </div>
        ))}
      </div>

      {/* 🔥 Quantity */}
      <div style={{ marginTop: 20 }}>
        <label>Quantity: </label>
        <input
          type="number"
          value={quantity}
          min="1"
          onChange={(e) => setQuantity(Number(e.target.value))}
        />
      </div>

      {/* 🔥 Order Button */}
      <button
        onClick={placeOrder}
        style={{
          marginTop: 20,
          padding: "10px 20px",
          backgroundColor: "green",
          color: "white",
          border: "none",
          borderRadius: 5
        }}
      >
        Place Order
      </button>

      {/* 🔥 Message */}
      <p style={{ marginTop: 20 }}>{message}</p>
    </div>
  );
}

export default Dashboard;