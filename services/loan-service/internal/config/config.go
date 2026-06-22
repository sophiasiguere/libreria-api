package config

import (
	"fmt"
	"os"
	"strconv"
	"time"
)

type Config struct {
	// Server
	APIPort int
	Env     string // dev, test, prod

	// Database
	DBHost     string
	DBPort     int
	DBUser     string
	DBPassword string
	DBName     string
	DBSSLMode  string

	// Kafka
	KafkaBrokers      []string
	KafkaMaxRetries   int
	KafkaRetryBackoff time.Duration

	// External APIs
	LibraryAPIURL string

	// Logging
	LogLevel string
}

func Load() (*Config, error) {
	cfg := &Config{
		APIPort:           getEnvInt("API_PORT", 8081),
		Env:               getEnv("ENV", "dev"),
		DBHost:            getEnv("DB_HOST", "localhost"),
		DBPort:            getEnvInt("DB_PORT", 5432),
		DBUser:            getEnv("DB_USER", "postgres"),
		DBPassword:        getEnv("DB_PASSWORD", "postgres"),
		DBName:            getEnv("DB_NAME", "prestamos"),
		DBSSLMode:         getEnv("DB_SSLMODE", "disable"),
		KafkaBrokers:      []string{getEnv("KAFKA_BROKER", "localhost:9092")},
		KafkaMaxRetries:   getEnvInt("KAFKA_MAX_RETRIES", 5),
		KafkaRetryBackoff: time.Duration(getEnvInt("KAFKA_RETRY_BACKOFF_MS", 1000)) * time.Millisecond,
		LibraryAPIURL:     getEnv("LIBRARY_API_URL", "http://localhost:8080"),
		LogLevel:          getEnv("LOG_LEVEL", "info"),
	}

	return cfg, nil
}

// DSN retorna el Data Source Name para PostgreSQL.
func (c *Config) DSN() string {
	return fmt.Sprintf(
		"host=%s port=%d user=%s password=%s dbname=%s sslmode=%s",
		c.DBHost, c.DBPort, c.DBUser, c.DBPassword, c.DBName, c.DBSSLMode,
	)
}

func getEnv(key, defaultValue string) string {
	if value, ok := os.LookupEnv(key); ok {
		return value
	}
	return defaultValue
}

func getEnvInt(key string, defaultValue int) int {
	if value, ok := os.LookupEnv(key); ok {
		if intVal, err := strconv.Atoi(value); err == nil {
			return intVal
		}
	}
	return defaultValue
}
