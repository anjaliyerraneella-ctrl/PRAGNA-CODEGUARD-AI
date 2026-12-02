
import { useState } from "react";
import "./App.css";

function App() {
  const [code, setCode] = useState("");
  const [fileName, setFileName] = useState("");
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [risk, setRisk] = useState("");
  const [passedTests, setPassedTests] = useState(0);
const [failedTests, setFailedTests] = useState(0);
const downloadReport = () => {
  const report = `
========================================
       PRAGNA CODEGUARD AI REPORT
========================================

File Name: ${fileName || "Manual Code"}
Date: ${new Date().toLocaleString()}

----------- ANALYSIS RESULTS -----------

Status: ${result.status}
Bugs Detected: ${result.bugsDetected}
Risk Level: ${risk}
----------- BASIC CODE CHECK SUMMARY --------------- 

Basic Checks Passed: ${passedTests}
Issues Found: ${failedTests}
Automated Tests:
${(result.automatedTests || []).join("\n")}

----------- SUGGESTED FIXES ------------

${result.suggestion}

----------- AI MODEL ANALYSIS ----------

${result.aiAnalysis}

----------- ORIGINAL SOURCE CODE -------

${code}

========================================
       END OF REPORT
========================================
`;

  const blob = new Blob([report], {
    type: "text/plain;charset=utf-8"
  });

  const url = window.URL.createObjectURL(blob);

  const link = document.createElement("a");
  link.href = url;
  link.download = "Pragna-Codeguard-Report.txt";

  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);

  window.URL.revokeObjectURL(url);
};
const clearAll = () => {
  setCode("");
  setFileName("");
  setResult(null);
  setRisk("");
  setPassedTests(0);
  setFailedTests(0);
};
  const analyzeCode = async () => {
    if (!code.trim()) {
      alert("Please enter code");
      return;
    }

    setLoading(true);
    setResult(null);

    try {
      const response = await fetch(
        "http://localhost:8080/api/analysis/analyze",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json"
          },
          body: JSON.stringify({ code: code })
        }
      );

      const data = await response.json();
setResult(data);

if (data.bugsDetected === 0) {
  setRisk("Low Risk");
} else if (data.bugsDetected <= 2) {
  setRisk("Medium Risk");
} else {
  setRisk("High Risk");
}
setPassedTests(data.bugsDetected === 0 ? 3 : 3 - data.bugsDetected);
setFailedTests(data.bugsDetected);
    } catch (error) {
      alert("Backend connection failed. Check port 8080.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="app">
      <header>
        <h1>🛡️ PRAGNA CODEGUARD AI</h1>
        <p>AI-Powered Bug Prediction Platform</p>
      </header>

      <nav>
        Dashboard | Risk Analysis | AI Tests | Suggested Fixes
      </nav>

      <main>
        <div className="panel">
          <h2>Upload Your Project / Enter Code</h2>
          <p>Enter your source code below.</p>
          <input
  type="file"
  accept=".java,.txt"
  onChange={(e) => {
    const file = e.target.files[0];

    if (file) {
      setFileName(file.name);

      const reader = new FileReader();

      reader.onload = (event) => {
        setCode(event.target.result);
      };

      reader.readAsText(file);
    }
  }}
/>

{fileName && <p>Selected File: {fileName}</p>}

          <textarea
            value={code}
            onChange={(e) => setCode(e.target.value)}
            placeholder="Paste Java code here..."
          />

          <button onClick={analyzeCode} disabled={loading}>
            {loading ? "Analyzing..." : "Analyze Code"}
          </button>
        </div>

        {result && (
          <div className="results">
            <h2>Analysis Results</h2>
            <h3>Status: {result.status}</h3>
            <h1>Bugs Detected: {result.bugsDetected}</h1>
            <h2>Risk Level: {risk}</h2>
            <h3>Basic Code Check Summary</h3>
<p>Basic Checks Passed: {passedTests}</p>
<p>Issues Found: {failedTests}</p>
            <p>{result.message}</p>
            <p>Suggestion: {result.suggestion}</p>
            <h3>🤖 AI Model Analysis</h3>
<p style={{ whiteSpace: "pre-wrap" }}>
  {result.aiAnalysis}
</p>
<h3>🧪 Automated Code Tests</h3>

<ul>
  {result.automatedTests?.map((test, index) => (
    <li key={index}>{test}</li>
  ))}
</ul>
            <button onClick={downloadReport}>
  Download Analysis Report
</button>
<button onClick={clearAll}>
  Clear All
</button>
          </div>
        )}
      </main>

      <footer>© 2026 PRAGNA CODEGUARD AI</footer>
    </div>
  );
}

export default App;
