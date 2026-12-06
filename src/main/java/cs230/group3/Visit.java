package cs230.group3;

public final class Visit {
	private Position from;
	private Position to;

	public Visit(Position from, Position to) {
		this.from = from;
		this.to = to;
	}

	public Position getFrom() {
		return from;
	}

	public Position getTo() {
		return to;
	}

	@Override
    public boolean equals(Object obj) {
        if (obj != null && obj.getClass() != Visit.class) {
            return false;
        }

		boolean fromEqual;
		if (((Visit) obj).getFrom() == null || from == null) {
			fromEqual = ((Visit) obj).getFrom() == from;
		} else {
			fromEqual = ((Visit) obj).getFrom().equals(from);
		}

		boolean toEqual;
		if (((Visit) obj).getTo() == null || from == null) {
			toEqual = ((Visit) obj).getTo() == from;
		} else {
			toEqual = ((Visit) obj).getTo().equals(to);
		}

        return fromEqual && toEqual;
    }
}
