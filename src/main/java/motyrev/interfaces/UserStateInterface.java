package motyrev.interfaces;

import motyrev.objects.UserState;

public interface UserStateInterface {

    //добавить запись
    void add(UserState userState);

    //удалить запись
    void delete(UserState userState);

}
