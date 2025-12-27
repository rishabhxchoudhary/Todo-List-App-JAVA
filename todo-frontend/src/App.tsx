import { Button } from "@heroui/react";

function App() {
  return (
    <div className="flex h-screen w-full items-center justify-center bg-gray-900 text-white">
      <div className="text-center">
        <h1 className="text-4xl font-bold text-blue-500">
          Tailwind v4 is Working!
        </h1>
        <p className="mt-4 text-gray-400">
          If you see this centered and styled, we are ready.
        </p>
        <Button color="primary">Click Me</Button>
      </div>
    </div>
  );
}

export default App;
