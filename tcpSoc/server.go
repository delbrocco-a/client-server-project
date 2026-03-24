package main

import (
	"bufio"
	"fmt"
	"log"
	"net"
	"strings"
)

func main() {
	// Here we create a listener and it's error data
	ln, err := net.Listen("tcp", "localhost:8000")

	// If we have an error already, log it
	if err != nil {
		log.Fatal(err)
	}

	// Format: Listening on that 
	fmt.Println("Listening on port 8000")

	// Accept any incoming connections
	// Retursn a net.Conn interface which reads and writes for us
	conn, err := ln.Accept()
	if err != nil {
		log.Fatal(err)
	}

	for {
		// We loop until we've read from the enitre buffer from the client
		message, err := bufio.NewReader(conn).ReadString('\n')
		if err != nil {
			log.Fatal(err)
		}

		// Change it to upper to show that we've actually done something
		fmt.Print("Message Received:", string(message))
		newmessage := strings.ToUpper(message)
		conn.Write([] byte(newmessage + "\n"))
	}
}