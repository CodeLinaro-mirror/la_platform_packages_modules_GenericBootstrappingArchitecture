package com.android.gbaservice.http;

import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;

interface IHTTPConnection {
    DataStack2App createAndSendTransaction(DataApp2Stack appData) throws IOException;
}
