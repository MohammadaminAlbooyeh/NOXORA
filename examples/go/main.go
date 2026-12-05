package main

import (
	"fmt"
	"time"
)

type Server struct {
	Addr    string
	Timeout time.Duration
}

func (s *Server) Start() error {
	if s.Addr == "" {
		return fmt.Errorf("missing address")
	}
	fmt.Printf("listening on %s (timeout %v)\n", s.Addr, s.Timeout)
	return nil
}

func main() {
	s := &Server{Addr: ":8080", Timeout: 5 * time.Second}
	_ = s.Start()
}
