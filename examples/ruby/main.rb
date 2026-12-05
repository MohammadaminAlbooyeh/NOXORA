# frozen_string_literal: true

class Greeter
  attr_reader :name

  def initialize(name = "world")
    @name = name
  end

  def greet = "Hello, #{name}!"
end

puts Greeter.new("noxora").greet if __FILE__ == $PROGRAM_NAME
