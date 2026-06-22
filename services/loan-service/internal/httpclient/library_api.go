package httpclient

import (
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"time"

	"github.com/biblioteca/loan-service/internal/app/errors"
)

type LibraryAPIClient struct {
	baseURL string
	client  *http.Client
}

// BookResponse es la respuesta del Servicio A sobre disponibilidad de libro.
type BookResponse struct {
	ID                   int64  `json:"id"`
	Titulo               string `json:"titulo"`
	Autor                string `json:"autor"`
	ISBN                 string `json:"isbn"`
	AnioPublicacion      int    `json:"anioPublicacion"`
	Genero               string `json:"genero"`
	CantidadTotal        int    `json:"cantidadTotal"`
	CantidadDisponible   int    `json:"cantidadDisponible"`
}

// NewLibraryAPIClient crea un cliente HTTP para el Servicio A.
func NewLibraryAPIClient(baseURL string) *LibraryAPIClient {
	return &LibraryAPIClient{
		baseURL: baseURL,
		client: &http.Client{
			Timeout: 5 * time.Second,
		},
	}
}

// BaseURL devuelve la URL base del cliente
func (c *LibraryAPIClient) BaseURL() string {
	return c.baseURL
}

// GetBook obtiene información de un libro (incluyendo copias disponibles).
func (c *LibraryAPIClient) GetBook(ctx context.Context, bookID string) (*BookResponse, error) {
	url := fmt.Sprintf("%s/api/libros/%s", c.baseURL, bookID)

	req, err := http.NewRequestWithContext(ctx, http.MethodGet, url, nil)
	if err != nil {
		return nil, errors.NewAppError(errors.ErrLibraryAPIUnreachable, err)
	}

	resp, err := c.client.Do(req)
	if err != nil {
		return nil, errors.NewAppError(errors.ErrLibraryAPIUnreachable, err)
	}
	defer resp.Body.Close()

	if resp.StatusCode == http.StatusNotFound {
		return nil, errors.ErrBookNotFound
	}

	if resp.StatusCode != http.StatusOK {
		body, _ := io.ReadAll(resp.Body)
		return nil, errors.NewAppError(
			errors.ErrLibraryAPIUnreachable,
			fmt.Errorf("unexpected status %d: %s", resp.StatusCode, string(body)),
		)
	}

	var book BookResponse
	if err := json.NewDecoder(resp.Body).Decode(&book); err != nil {
		return nil, errors.NewAppError(errors.ErrLibraryAPIUnreachable, err)
	}

	if book.CantidadDisponible <= 0 {
		return nil, errors.ErrInsufficientCopies
	}

	return &book, nil
}

// ReserveBook intenta reservar una copia (llamada POST al Servicio A).
func (c *LibraryAPIClient) ReserveBook(ctx context.Context, bookID string) error {
	url := fmt.Sprintf("%s/api/libros/%s/reserve", c.baseURL, bookID)

	req, err := http.NewRequestWithContext(ctx, http.MethodPost, url, nil)
	if err != nil {
		return errors.NewAppError(errors.ErrLibraryAPIUnreachable, err)
	}

	resp, err := c.client.Do(req)
	if err != nil {
		return errors.NewAppError(errors.ErrLibraryAPIUnreachable, err)
	}
	defer resp.Body.Close()

	if resp.StatusCode == http.StatusNotFound {
		return errors.ErrBookNotFound
	}

	if resp.StatusCode == http.StatusConflict {
		return errors.ErrInsufficientCopies
	}

	if resp.StatusCode != http.StatusOK && resp.StatusCode != http.StatusCreated {
		body, _ := io.ReadAll(resp.Body)
		return errors.NewAppError(
			errors.ErrLibraryAPIUnreachable,
			fmt.Errorf("unexpected status %d: %s", resp.StatusCode, string(body)),
		)
	}

	return nil
}
