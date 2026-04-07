from dataclasses import dataclass


@dataclass(frozen=True)
class Event:
    event_id: str
    name: str
    venue: str
    price: float

    def __str__(self) -> str:
        return f"'{self.name}' at {self.venue} (${self.price:.2f})"
