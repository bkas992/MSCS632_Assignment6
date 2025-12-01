package main

import (
	"fmt"
	"log"
	"os"
	"sync"
	"time"
)

func worker(id int, tasks <-chan string, wg *sync.WaitGroup, writer *os.File) {
	defer wg.Done()
	log.Printf("Worker %d started", id)

	for task := range tasks {
		if task == "STOP" {
			log.Printf("Worker %d stopping", id)
			return
		}

		// Simulate work
		time.Sleep(300 * time.Millisecond)

		result := fmt.Sprintf("Worker %d processed: %s\n", id, task)

		// Safe write
		_, err := writer.WriteString(result)
		if err != nil {
			log.Printf("Worker %d write error: %v", id, err)
		}
	}

	log.Printf("Worker %d finished", id)
}

func main() {
	workers := 4
	numTasks := 10

	tasks := make(chan string)
	var wg sync.WaitGroup

	// File output
	file, err := os.Create("go_output.txt")
	if err != nil {
		log.Fatalf("File error: %v", err)
	}
	defer file.Close()

	// Start workers
	for i := 1; i <= workers; i++ {
		wg.Add(1)
		go worker(i, tasks, &wg, file)
	}

	// Add tasks
	for i := 1; i <= numTasks; i++ {
		tasks <- fmt.Sprintf("Task %d", i)
	}

	// Stop signals
	for i := 0; i < workers; i++ {
		tasks <- "STOP"
	}

	close(tasks)
	wg.Wait()

	fmt.Println("Main finished. Output saved to go_output.txt")
}
