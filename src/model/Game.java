package model;

public class Game {
    private int id;
    private String title;
    private String genre;
    private String platform;
    private int yearLaunch;
    private String status;
    private int note; // 0 to 10

    /**
     * Constructor for Game.
     *
     * @param id          The unique identifier.
     * @param title       The title of the game.
     * @param genre       The genre of the game.
     * @param platform    The platform of the game.
     * @param yearLaunch  The launch year.
     * @param status      The status ("Jogando", "Concluído", "Wishlist").
     * @param note        The rating (0-10).
     */
    public Game(int id, String title, String genre, String platform, int yearLaunch, String status, int note) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.platform = platform;
        this.yearLaunch = yearLaunch;
        this.status = status;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public int getYearLaunch() { return yearLaunch; }
    public void setYearLaunch(int yearLaunch) { this.yearLaunch = yearLaunch; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }
}