
import { useState } from "react";
import "./App.css";

import {
  ReactFlow,
  Background,
  Controls,
  useNodesState,
  useEdgesState
} from "@xyflow/react";

import "@xyflow/react/dist/style.css";

function App() {
  const [owner, setOwner] = useState("ReethuHV");
  const [repo, setRepo] = useState("ChangeEcho");

  const [changedFile, setChangedFile] = useState(
    "src/main/java/com/changeecho/model/Repository.java"
  );

  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [graph, setGraph] = useState([]);
  const [nodes, setNodes, onNodesChange] = useNodesState([]);
  const [edges, setEdges, onEdgesChange] = useEdgesState([]);
  const [isInteractive, setIsInteractive] = useState(true);

  const analyzeImpact = async () => {
    setLoading(true);
    setError("");
    setResult(null);
    setGraph([]);
    setNodes([]);
    setEdges([]);

    try {
      // 1. Impact Analysis API
      const url =
        `http://localhost:8080/api/impact/analyze` +
        `?owner=${encodeURIComponent(owner)}` +
        `&repo=${encodeURIComponent(repo)}` +
        `&changedFile=${encodeURIComponent(changedFile)}`;

      const response = await fetch(url);

      if (!response.ok) {
        throw new Error("Unable to analyze repository.");
      }

      const data = await response.json();
      setResult(data);

      // 2. Dependency Graph API
      const graphResponse = await fetch(
        `http://localhost:8080/api/graph/dependencies?owner=${encodeURIComponent(owner)}&repo=${encodeURIComponent(repo)}`
      );

      if (!graphResponse.ok) {
        throw new Error("Unable to retrieve dependency graph.");
      }

      const graphData = await graphResponse.json();
      setGraph(graphData);

      // 3. Create graph nodes
      const newNodes = graphData.map((item, index) => {
        const isChanged = item.fileName === changedFile;

        const isAffected =
          data.affectedFiles?.includes(item.fileName);

        return {
          id: item.fileName,

          position: {
            x: (index % 2) * 450,
            y: Math.floor(index / 2) * 180
          },

          data: {
            label: item.fileName.split("/").pop()
          },

          style: {
            background: isChanged
              ? "#fee2e2"
              : isAffected
                ? "#ffedd5"
                : "#dbeafe",

            border: isChanged
              ? "2px solid #dc2626"
              : isAffected
                ? "2px solid #ea580c"
                : "2px solid #2563eb",

            borderRadius: "10px",
            padding: "12px",
            width: 220,
            fontWeight: "bold"
          }
        };
      });

      // 4. Create dependency edges
      const newEdges = graphData.flatMap((item) =>
        item.dependencies.map((dependency, index) => ({
          id: `${item.fileName}-${dependency}-${index}`,
          source: item.fileName,
          target: dependency,
          animated: true,
          label: "depends on"
        }))
      );

      setNodes(newNodes);
      setEdges(newEdges);

    } catch (err) {
      console.error(err);

      setError(
        "Could not complete analysis. Check that the backend is running and try again."
      );

    } finally {
      setLoading(false);
    }
  };

  // 5. Find test files
  const testFiles = graph.filter((file) =>
    file.fileName.includes("src/test/")
  );

  return (
    <div className="app">

      <header className="header">
        <h1>ChangeEcho</h1>
        <p>Intelligent Code Change Impact Analysis</p>
      </header>

      <main className="container">

        <section className="welcome">
          <h2>Analyze Your Code Changes</h2>

          <p>
            Identify affected files and understand the risk
            before making changes to your repository.
          </p>
        </section>

        {/* Repository Details */}
        <section className="panel">

          <h3>Repository Details</h3>

          <label>GitHub Owner</label>
          <input
            value={owner}
            onChange={(e) => setOwner(e.target.value)}
            placeholder="Enter GitHub owner"
          />

          <label>Repository Name</label>
          <input
            value={repo}
            onChange={(e) => setRepo(e.target.value)}
            placeholder="Enter repository name"
          />

          <label>Changed File Path</label>
          <input
            value={changedFile}
            onChange={(e) => setChangedFile(e.target.value)}
            placeholder="Enter the changed file path"
          />

          <button onClick={analyzeImpact} disabled={loading}>
            {loading ? "Analyzing..." : "Analyze Impact"}
          </button>

        </section>

        {/* Error Message */}
        {error && (
          <p className="error">{error}</p>
        )}

        {/* Impact Analysis Results */}
        {result && (
          <section className="panel results">

            <h3>Impact Analysis Results</h3>

            <div className="result-item">
              <strong>Changed File</strong>
              <p>{result.changedFile}</p>
            </div>

            <div className="result-item">
              <strong>Risk Level</strong>

              <p className={`risk ${result.riskLevel?.toLowerCase()}`}>
                {result.riskLevel}
              </p>
            </div>

            <div className="result-item">
              <strong>Affected Files</strong>

              {result.affectedFiles?.length > 0 ? (
                <ul>
                  {result.affectedFiles.map((file, index) => (
                    <li key={index}>{file}</li>
                  ))}
                </ul>
              ) : (
                <p>No affected files found.</p>
              )}

            </div>

          </section>
        )}

        {/* Recommended Tests */}
        {graph.length > 0 && (
          <section className="panel">

            <h3>Recommended Tests</h3>

            {testFiles.length > 0 ? (
              <ul>
                {testFiles.map((file, index) => (
                  <li key={index}>{file.fileName}</li>
                ))}
              </ul>
            ) : (
              <p>No test files found in this repository.</p>
            )}

            <p>
              These are the test files currently available
              in your repository.
            </p>

          </section>
        )}

        {/* Dependency Graph */}
        {graph.length > 0 && (
          <section className="panel">

            <h3>Dependency Graph Visualization</h3>

            <button
              onClick={() =>
                setIsInteractive(!isInteractive)
              }
            >
              {isInteractive
                ? "Disable Interactivity"
                : "Enable Interactivity"}
            </button>

            <div style={{ width: "100%", height: "550px" }}>

              <ReactFlow
                nodes={nodes}
                edges={edges}
                onNodesChange={onNodesChange}
                onEdgesChange={onEdgesChange}
                nodesDraggable={isInteractive}
                fitView
              >
                <Background />
                <Controls />
              </ReactFlow>

            </div>

          </section>
        )}

      </main>

      <footer>
        ChangeEcho | Code Change Impact Analysis
      </footer>

    </div>
  );
}

export default App;
