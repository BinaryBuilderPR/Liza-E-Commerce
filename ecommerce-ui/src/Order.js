function Order() {

  const createOrder = async () => {
    const token = localStorage.getItem("token");

    const res = await fetch("http://localhost:8080/orders", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "Authorization": "Bearer " + token
      },
      body: JSON.stringify({
        customerId: "69f4d537b5395c666d3732b5",
        items: [
          {
            productId: "69f1a82a860c352c2a2e1595",
            quantity: 1
          }
        ]
      })
    });

    const data = await res.json();
    console.log(data);
  };

  return (
    <div>
      <h2>Create Order</h2>
      <button onClick={createOrder}>Place Order</button>
    </div>
  );
}

export default Order;