abstract class User {
    protected String name;
    protected String lastName;
    protected String id;
    protected String postId;
    protected String adress;

    public User(String name, String lastName, String id,
            String postId, String adress) {
        this.name = name;
        this.lastName = lastName;
        this.id = id;
        this.postId = postId;
        this.adress = adress;
    }

    // ---------setters
    public void setName(String name) {
        this.name = name;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setAdress(String adress) {
        this.adress = adress;
    }

    // ------getters-------
    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getId() {
        return id;
    }

    public String getPostId() {
        return postId;
    }

    public String getAdress() {
        return adress;
    }

}
