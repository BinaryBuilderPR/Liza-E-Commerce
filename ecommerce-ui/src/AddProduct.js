import { useState } from "react";

function AddProduct({ onProductAdded }) {
  const [name, setName] = useState("");
  const [price, setPrice] = useState("");
  const [stock, setStock] = useState("");
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("token");

  const addProduct = async () => {
    const productRes = await fetch("http://localhost:8080/products", {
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

    const product = await productRes.json();

    if (!productRes.ok) {
      setMessage(product.message || "Product could not be added");
      return;
    }

    setMessage("Product added");
    setName("");
    setPrice("");
    setStock("");
    onProductAdded?.();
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
