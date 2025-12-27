import { useCallback, useEffect, useState } from "react";
import {
  Navbar,
  NavbarBrand,
  NavbarContent,
  Button,
  Card,
  CardBody,
  Checkbox,
  Chip,
  Spinner,
  Input,
} from "@heroui/react";
import { useAuth } from "../context/AuthContext";
import api from "../lib/api";
import { useDisclosure } from "@heroui/react"; // <--- Import this
import CreateTodoModal from "../components/CreateTodoModal"; // <--- Import this
import { debounce } from "lodash";

interface Todo {
  id: number;
  title: string;
  description: string;
  completed: boolean;
}

export default function DashboardPage() {
  const { logout } = useAuth();
  const [searchQuery, setSearchQuery] = useState("");

  const [todos, setTodos] = useState<Todo[]>([]);
  const [loading, setLoading] = useState(true);

  const { isOpen, onOpen, onOpenChange } = useDisclosure();

  useEffect(() => {
    fetchTodos();
    return () => debouncedFetch.cancel();
  }, []);

  const debouncedFetch = useCallback(
    debounce((query: string) => {
      fetchTodos(query);
    }, 500),
    []
  );

  const handleSearchChange = (value: string) => {
    setSearchQuery(value);
    debouncedFetch(value);
  };

  const fetchTodos = async (query = "") => {
    setLoading(true);
    try {
      const params = query ? { search: query } : {};
      const response = await api.get<Todo[]>("/todos", { params });
      setTodos(response.data);
    } catch (error) {
      console.error("Failed to fetch todos", error);
    } finally {
      setLoading(false);
    }
  };

  const handleToggle = async (todo: Todo) => {
    try {
      setTodos((prev) =>
        prev.map((t) =>
          t.id === todo.id ? { ...t, completed: !t.completed } : t
        )
      );

      await api.put(`/todos/${todo.id}`, {
        title: todo.title,
        description: todo.description,
        completed: !todo.completed,
      });
    } catch (error) {
      console.error("Failed to update todo", error);
      fetchTodos();
    }
  };

  const handleDelete = async (id: number) => {
    if (!confirm("Are you sure you want to delete this task?")) return;

    try {
      setTodos((prev) => prev.filter((t) => t.id !== id));
      await api.delete(`/todos/${id}`);
    } catch (error) {
      console.error("Failed to delete todo", error);
      fetchTodos();
    }
  };

  return (
    <div className="min-h-screen w-screen bg-gray-50 dark:bg-gray-900">
      <Navbar className="bg-white dark:bg-gray-800 shadow-sm">
        <NavbarBrand>
          <p className="font-bold text-inherit text-xl">✅ TodoPlatform</p>
        </NavbarBrand>
        <NavbarContent justify="end">
          <Button color="primary" onPress={logout}>
            Log Out
          </Button>
        </NavbarContent>
      </Navbar>

      <div className="container mx-auto max-w-3xl p-6">
        <div className="mb-6 flex items-center justify-between">
          <h1 className="text-3xl font-bold">My Tasks</h1>
          <Button color="primary" onPress={onOpen}>
            + New Task
          </Button>{" "}
        </div>

        <div className="mb-6">
          <Input
            placeholder="Search tasks..."
            value={searchQuery}
            onValueChange={handleSearchChange} // Call our wrapper handler
            isClearable
            onClear={() => handleSearchChange("")} // Clear search
            startContent={
              <span className="text-default-400 text-small">🔍</span>
            }
          />
        </div>

        {loading && (
          <div className="flex justify-center p-10">
            <Spinner size="lg" />
          </div>
        )}

        {!loading && todos.length === 0 && (
          <div className="text-center text-gray-500 mt-10">
            <p>You have no tasks yet. Create one!</p>
          </div>
        )}

        <div className="space-y-3">
          {todos.map((todo) => (
            <Card key={todo.id} className="w-full">
              <CardBody className="flex flex-row items-center justify-between p-4">
                <div className="flex items-center gap-4">
                  <Checkbox
                    isSelected={todo.completed}
                    color="success"
                    lineThrough
                    onValueChange={() => handleToggle(todo)}
                  />
                  <div>
                    <h3
                      className={`text-lg font-semibold ${
                        todo.completed ? "text-gray-400" : ""
                      }`}
                    >
                      {todo.title}
                    </h3>
                    {todo.description && (
                      <p className="text-sm text-gray-500">
                        {todo.description}
                      </p>
                    )}
                  </div>
                </div>

                <div className="flex gap-2">
                  <Chip
                    color={todo.completed ? "success" : "warning"}
                    variant="flat"
                    size="sm"
                  >
                    {todo.completed ? "Done" : "Pending"}
                  </Chip>
                </div>
                <Button
                  isIconOnly
                  color="danger"
                  variant="light"
                  size="sm"
                  onPress={() => handleDelete(todo.id)}
                >
                  🗑️
                </Button>
              </CardBody>
            </Card>
          ))}
        </div>
      </div>
      <CreateTodoModal
        isOpen={isOpen}
        onOpenChange={onOpenChange}
        onTodoCreated={fetchTodos}
      />
    </div>
  );
}
