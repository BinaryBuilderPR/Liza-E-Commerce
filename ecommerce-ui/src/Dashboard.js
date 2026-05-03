import { useEffect, useState } from "react";

function Dashboard() {
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [customerId, setCustomerId] = useState("");
  const [productId, setProductId] = useState("");
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("token");

  useEffect(() => {
    fetch("http://localhost:8080/customers", {
      headers: { Authorization: "Bearer " + token }
    })
      .then(res => res.json())
      .then(setCustomers);

    fetch("http://localhost:8080/products", {
      headers: { Authorization: "Bearer " + token }
    })
      .then(res => res.json())
      .then(setProducts);
  }, []);

  const placeOrder = async () => {
    const res = await fetch("http://localhost:8080/orders", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        customerId,
        items: [{ productId, quantity: 1 }]
      })
    });

    const data = await res.json();
    setMessage("Order placed! ₹" + data.totalAmount);
  };

  return (
    <div style={{ padding: 20 }}>
      <h2>Dashboard</h2>

      <div>
        <label>Select Customer:</label>
        <select onChange={(e) => setCustomerId(e.target.value)}>
          <option>Select</option>
          {customers.map(c => (
            <option key={c.id} value={c.id}>
              {c.name} ({c.email})
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Select Product:</label>
        <select onChange={(e) => setProductId(e.target.value)}>
          <option>Select</option>
          {products.map(p => (
            <option key={p.id} value={p.id}>
              {p.name} - ₹{p.price}
            </option>
          ))}
        </select>
      </div>

      <button onClick={placeOrder}>Place Order</button>

      <p>{message}</p>
    </div>
  );
}

export default Dashboard;