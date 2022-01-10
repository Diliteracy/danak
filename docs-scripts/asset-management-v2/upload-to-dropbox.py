import dropbox
import os
import glob

access_token = "pYkQIZiSy5AAAAAAAAABWriwBwMUByUUv_RZk4Gj5csWa84XVdhrP3pT2s1Ad7Aj"
dbx = dropbox.Dropbox(access_token, timeout=900)
files_folder = "files_to_upload/"


def upload(
    dbx,
    file_path,
    target_path,
    chunk_size=4 * 1024 * 1024,
):
    with open(file_path, "rb") as f:
        file_size = os.path.getsize(file_path)
        chunk_size = 4 * 1024 * 1024
        if file_size <= chunk_size:
            print(dbx.files_upload(f.read(), target_path))
        else:
            upload_session_start_result = dbx.files_upload_session_start(
                f.read(chunk_size)
            )
            cursor = dropbox.files.UploadSessionCursor(
                session_id=upload_session_start_result.session_id,
                offset=f.tell(),
            )
            commit = dropbox.files.CommitInfo(path=target_path)
            while f.tell() < file_size:
                if (file_size - f.tell()) <= chunk_size:
                    print(
                        dbx.files_upload_session_finish(
                            f.read(chunk_size), cursor, commit
                        )
                    )
                else:
                    dbx.files_upload_session_append_v2(
                        f.read(chunk_size),
                        cursor
                    )
                    cursor.offset = f.tell()


def main():
    for file_path in glob.iglob(files_folder + '**/**', recursive=True):
        if not os.path.isdir(file_path):
            upload(dbx, file_path, "/" + file_path.split(files_folder)[1])


if __name__=="__main__":
    main()