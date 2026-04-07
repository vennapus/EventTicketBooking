from dataclasses import dataclass


@dataclass(frozen=True)
class TicketRequest:
    event_id: str
    quantity: int

    def __str__(self) -> str:
        return f"TicketRequest(event='{self.event_id}', qty={self.quantity})"
