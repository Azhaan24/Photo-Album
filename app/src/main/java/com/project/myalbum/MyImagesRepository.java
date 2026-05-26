package com.project.myalbum;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyImagesRepository {
    private MyImagesDao myImagesDao;
    private LiveData<List<MyImages>> imagesList;

    ExecutorService executorService = Executors.newSingleThreadExecutor();
    public MyImagesRepository(Application application){
        MyImagesDatabase database = MyImagesDatabase.getInstance(application);
        myImagesDao = database.myImagesDao();
        imagesList = myImagesDao.getAllImages();
    }
    public void insert(MyImages myImages){
        //new InsertImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.insert(myImages);
            }
        });
    }
    public void delete(MyImages myImages){
        //new DeleteImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.delete(myImages);
            }
        });
    }
    public void update(MyImages myImages){
        //new UpdateImageAsyncTask(myImagesDao).execute(myImages);
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                myImagesDao.update(myImages);
            }
        });
    }
    public LiveData<List<MyImages>> getAllImages(){
        return imagesList;
    }
   /* private static class InsertImageAsyncTask extends AsyncTask<MyImages,Void,Void>{
        MyImagesDao myImagesDao;

        public InsertImageAsyncTask(MyImagesDao myImagesDao) {
            this.myImagesDao = myImagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {
            myImagesDao.insert(myImages[0]);
            return null;
        }
    }
    private static class DeleteImageAsyncTask extends AsyncTask<MyImages,Void,Void>{
        MyImagesDao myImagesDao;

        public DeleteImageAsyncTask(MyImagesDao myImagesDao) {
            this.myImagesDao = myImagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {
            myImagesDao.delete(myImages[0]);
            return null;
        }
    }
    private static class UpdateImageAsyncTask extends AsyncTask<MyImages,Void,Void>{
        MyImagesDao myImagesDao;

        public UpdateImageAsyncTask(MyImagesDao myImagesDao) {
            this.myImagesDao = myImagesDao;
        }

        @Override
        protected Void doInBackground(MyImages... myImages) {
            myImagesDao.update(myImages[0]);
            return null;
        }
    }*/
}
