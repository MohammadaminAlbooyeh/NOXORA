using System;
using System.Threading.Tasks;

namespace Noxora.Example;

public record User(string Name, bool Active = true);

public static class Program
{
    public static async Task Main(string[] args)
    {
        var user = new User("ada");
        await Task.Delay(TimeSpan.FromMilliseconds(250));
        Console.WriteLine($"Hello {user.Name}, active: {user.Active}");
    }
}
