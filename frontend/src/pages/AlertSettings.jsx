import { useState } from "react";

function AlertSettings() {
  const savedSettings = JSON.parse(
    localStorage.getItem("alertSettings") || "null"
  );

  const [emailEnabled, setEmailEnabled] = useState(
    savedSettings?.emailEnabled ?? true
  );

  // Telegram notifications are disabled by default
  const [telegramEnabled, setTelegramEnabled] = useState(
    savedSettings?.telegramEnabled ?? false
  );

  const handleSave = () => {
    const settings = {
      emailEnabled,
      telegramEnabled,
    };

    localStorage.setItem("alertSettings", JSON.stringify(settings));

    alert("Alert preferences saved successfully!");
  };

  return (
    <div>
      <h1>Alert Settings</h1>

      <p>
        Manage how you receive price drop and restock notifications.
      </p>

      <p style={{ color: "orange" }}>
        Note: These settings are currently saved in your browser
        using localStorage. Backend synchronization is pending.
      </p>

      <div>
        <h3>Email Notifications</h3>

        <label>
          <input
            type="checkbox"
            checked={emailEnabled}
            onChange={(e) => setEmailEnabled(e.target.checked)}
          />
          Enable Email Notifications
        </label>
      </div>

      <br />

      <div>
        <h3>Telegram Notifications</h3>

        <label>
          <input
            type="checkbox"
            checked={telegramEnabled}
            onChange={(e) => setTelegramEnabled(e.target.checked)}
          />
          Enable Telegram Notifications
        </label>
      </div>

      <br />

      <button onClick={handleSave}>Save Settings</button>
    </div>
  );
}

export default AlertSettings;