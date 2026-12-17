function Login() {
  const handleLogin = (e) => {
    e.preventDefault();
    alert("Login backend integration is pending.");
  };

  return (
    <div>
      <h1>Customer Login</h1>
      <p>Welcome back to Price Drop & Restock Sniper!</p>

      <form onSubmit={handleLogin}>
        <div>
          <label>Email Address</label>
          <br />
          <input
            type="email"
            placeholder="Enter your email"
            required
          />
        </div>

        <br />

        <div>
          <label>Password</label>
          <br />
          <input
            type="password"
            placeholder="Enter your password"
            required
          />
        </div>

        <br />

        <button type="submit">Login</button>
      </form>
    </div>
  );
}

export default Login;