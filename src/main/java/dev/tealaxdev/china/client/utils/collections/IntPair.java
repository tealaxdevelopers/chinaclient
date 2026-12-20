package dev.tealaxdev.china.client.utils.collections;

public record IntPair(
   int first,
   int second
) {
   public double squaredDistanceTo(IntPair other) {
      // Widen before subtracting: int subtraction wraps for extreme
      // coordinates, and a plain multiply is both exact and cheaper than pow.
      double firstDifference = (double)this.first - other.first;
      double secondDifference = (double)this.second - other.second;
      return firstDifference * firstDifference + secondDifference * secondDifference;
   }

   public double distanceTo(IntPair other) {
      return Math.sqrt(this.squaredDistanceTo(other));
   }

   public IntPair add(IntPair other) {
      return new IntPair(this.first + other.first, this.second + other.second);
   }

}
