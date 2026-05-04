import { useState } from "react";

function AddProduct() {
  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [stock, setStock] = useState("");
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("token");

  const addProduct = async () => {
    const res = await fetch("http://localhost:8080/products", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: "Bearer " + token
      },
      body: JSON.stringify({
        name,
        price: Number(price),
        stock: Number(stock)
      })
    });

    const data = await res.json();

    if (res.ok) {
      setMessage("✅ Product added!");
      setName("");
      setPrice("");
      setStock("");
    } else {
      setMessage("❌ " + data.message);
    }
  };

  return (
    <div style={{ marginTop: 30 }}>
      <h3>Add Product</h3>

      <input
        placeholder="Name"
        value={name}
        onChange={(e) => setName(e.target.value)}
      /><br/>

      <input
        placeholder="Price"
        value={price}
        onChange={(e) => setPrice(e.target.value)}
      /><br/>

      <input
        placeholder="Stock"
        value={stock}
        onChange={(e) => setStock(e.target.value)}
      /><br/>

      <button onClick={addProduct}>Add Product</button>

      <p>{message}</p>
    </div>
  );
}

export default AddProduct;