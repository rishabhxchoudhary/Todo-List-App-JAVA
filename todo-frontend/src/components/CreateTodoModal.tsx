import {
  Modal,
  ModalContent,
  ModalHeader,
  ModalBody,
  ModalFooter,
  Button,
  Input,
  Textarea,
} from "@heroui/react";
import { useForm } from "react-hook-form";
import { useState } from "react";
import api from "../lib/api";

interface CreateTodoModalProps {
  isOpen: boolean;
  onOpenChange: () => void;
  onTodoCreated: () => void; // Callback to refresh parent list
}

export default function CreateTodoModal({
  isOpen,
  onOpenChange,
  onTodoCreated,
}: CreateTodoModalProps) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm();
  const [loading, setLoading] = useState(false);

  const onSubmit = async (data: any) => {
    setLoading(true);
    try {
      // Default completed to false
      await api.post("/todos", { ...data, completed: false });

      // Success:
      reset(); // Clear form
      onTodoCreated(); // Tell parent to refresh
      onOpenChange(); // Close modal
    } catch (error) {
      console.error("Failed to create todo", error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Modal isOpen={isOpen} onOpenChange={onOpenChange} placement="top-center">
      <ModalContent>
        {(onClose) => (
          <form onSubmit={handleSubmit(onSubmit)}>
            <ModalHeader className="flex flex-col gap-1">
              Create New Task
            </ModalHeader>
            <ModalBody>
              <Input
                autoFocus
                label="Title"
                placeholder="What needs to be done?"
                variant="bordered"
                {...register("title", { required: true })}
                isInvalid={!!errors.title}
                errorMessage="Title is required"
              />
              <Textarea
                label="Description"
                placeholder="Add details (optional)"
                variant="bordered"
                {...register("description")}
              />
            </ModalBody>
            <ModalFooter>
              <Button color="danger" variant="flat" onPress={onClose}>
                Cancel
              </Button>
              <Button color="primary" type="submit" isLoading={loading}>
                Create Task
              </Button>
            </ModalFooter>
          </form>
        )}
      </ModalContent>
    </Modal>
  );
}
