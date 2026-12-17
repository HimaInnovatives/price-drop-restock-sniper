function Signup() {
  const handleSignup = (e) => {
    e.preventDefault();
    alert("Signup backend integration is pending.");
  };

  return (
    <div>
      <h1>Create Customer Account</h1>
      <p>Join Price Drop & Restock Sniper!</p>

      <form onSubmit={handleSignup}>
        <div>
          <label>Full Name</label>
          <br />
          <input
            type="text"
            placeholder="Enter your name"
            required
          />
        </div>

        <br />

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
            placeholder="Create a password"
            required
          />
        </div>

        <br />

        <button type="submit">Sign Up</button>
      </form>
    </div>
  );
}

export default Signup;